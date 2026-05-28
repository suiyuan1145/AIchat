import os
import json
import traceback
from pathlib import Path
from typing import Any, Literal

import torch
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from transformers import AutoModelForCausalLM, AutoTokenizer


# 这些配置都可以通过环境变量覆盖，方便不改代码就切换模型或生成参数。
MODEL_ID = os.getenv("MODEL_ID", "Qwen/Qwen2.5-1.5B-Instruct")
MODEL_DIR = os.getenv("MODEL_DIR", str(Path("models") / "Qwen2.5-1.5B-Instruct"))
DEVICE_MAP = os.getenv("DEVICE_MAP", "auto")
TORCH_DTYPE = os.getenv("TORCH_DTYPE", "auto")
MAX_NEW_TOKENS = int(os.getenv("MAX_NEW_TOKENS", "1024"))
TEMPERATURE = float(os.getenv("TEMPERATURE", "0.7"))
TOP_P = float(os.getenv("TOP_P", "0.9"))

app = FastAPI(title="EduChat R1 Local API", version="0.1.0")

# 模型启动时只加载一次，后续所有请求复用同一份 tokenizer/model。
tokenizer = None
model = None


class ChatMessage(BaseModel):
    """单条对话消息。"""

    role: Literal["system", "user", "assistant"]
    content: str


class ChatRequest(BaseModel):
    """聊天接口：输入历史消息，返回一条助手回复。"""

    messages: list[ChatMessage]
    max_tokens: int | None = Field(default=None, ge=1)
    temperature: float | None = Field(default=None, ge=0)
    top_p: float | None = Field(default=None, gt=0, le=1)


class JudgeRequest(BaseModel):
    """判断接口：根据历史对话评估各专业适合概率。"""

    messages: list[ChatMessage]
    majors: list[str] = Field(min_length=1, max_length=50)
    max_tokens: int | None = Field(default=1024, ge=1)
    temperature: float | None = Field(default=0, ge=0)
    top_p: float | None = Field(default=1, gt=0, le=1)


def _dtype() -> str | torch.dtype:
    """把环境变量里的 dtype 字符串转换成 PyTorch 能识别的 dtype。用处不大，但可以避免在代码里写死 torch.float16 之类的。"""

    if TORCH_DTYPE == "auto":
        return "auto"
    if TORCH_DTYPE in {"float16", "fp16"}:
        return torch.float16
    if TORCH_DTYPE in {"bfloat16", "bf16"}:
        return torch.bfloat16
    if TORCH_DTYPE in {"float32", "fp32"}:
        return torch.float32
    raise RuntimeError(f"Unsupported TORCH_DTYPE={TORCH_DTYPE!r}")


def _local_model_ready(model_path: Path) -> bool:
    """判断本地模型目录是否完整；不完整时回退到 Hugging Face repo id。"""

    if not (model_path / "config.json").exists():
        return False

    index_path = model_path / "model.safetensors.index.json"
    if index_path.exists():
        # 分片模型会在 index 文件里记录每个权重应该在哪个 safetensors 文件里。
        data = json.loads(index_path.read_text(encoding="utf-8"))
        shards = set(data.get("weight_map", {}).values())
        return bool(shards) and all((model_path / shard).exists() for shard in shards)

    return any(model_path.glob("*.safetensors")) or any(model_path.glob("*.bin"))


def load_model() -> None:
    """加载 tokenizer 和模型；FastAPI 启动时调用一次。目前没有实现热加载，后续可以加个接口来支持。"""

    global tokenizer, model
    if tokenizer is not None and model is not None:
        return

    model_path = Path(MODEL_DIR)
    # 本地模型完整就从本地加载，否则让 transformers 自动从 Hugging Face 下载/缓存。
    source = str(model_path) if _local_model_ready(model_path) else MODEL_ID
    tokenizer = AutoTokenizer.from_pretrained(source, trust_remote_code=True)
    model = AutoModelForCausalLM.from_pretrained(
        source,
        torch_dtype=_dtype(),
        device_map=DEVICE_MAP,
        trust_remote_code=True,
        low_cpu_mem_usage=True,
    )
    model.eval()


def _require_model() -> None:
    if tokenizer is None or model is None:
        raise HTTPException(status_code=503, detail="Model is not loaded.")


def _generate(
    messages: list[dict[str, str]],
    max_tokens: int | None,
    temperature: float | None,
    top_p: float | None,
) -> tuple[str, dict[str, int]]:
    """统一的模型生成函数，供聊天接口和业务接口复用。"""

    _require_model()

    # 使用模型自带的 chat template，把多轮消息拼成模型能理解的提示词。
    prompt = tokenizer.apply_chat_template(messages, tokenize=False, add_generation_prompt=True)
    inputs = tokenizer(prompt, return_tensors="pt")
    device = next(model.parameters()).device
    inputs = {key: value.to(device) for key, value in inputs.items()}

    actual_temperature = TEMPERATURE if temperature is None else temperature
    generation_kwargs = {
        "max_new_tokens": max_tokens or MAX_NEW_TOKENS,
        "pad_token_id": tokenizer.eos_token_id,
    }
    # temperature=0 时使用确定性生成，不传 temperature/top_p，避免部分版本告警或报错。
    if actual_temperature > 0:
        generation_kwargs["do_sample"] = True
        generation_kwargs["temperature"] = actual_temperature
        generation_kwargs["top_p"] = TOP_P if top_p is None else top_p
    else:
        generation_kwargs["do_sample"] = False

    with torch.inference_mode():
        output_ids = model.generate(**inputs, **generation_kwargs)

    # 只取新生成的 token，避免把用户输入的 prompt 一起 decode 回来。
    new_tokens = output_ids[0][inputs["input_ids"].shape[-1] :]
    content = tokenizer.decode(new_tokens, skip_special_tokens=True).strip()
    usage = {
        "prompt_tokens": int(inputs["input_ids"].shape[-1]),
        "completion_tokens": int(new_tokens.shape[-1]),
        "total_tokens": int(output_ids.shape[-1]),
    }
    return content, usage


def _extract_json_object(text: str) -> dict[str, Any]:
    """从模型输出中提取 JSON；模型多输出解释文字时也尽量兼容。"""

    try:
        return json.loads(text)
    except json.JSONDecodeError:
        start = text.find("{")
        end = text.rfind("}")
        if start == -1 or end == -1 or end <= start:
            raise HTTPException(status_code=502, detail={"message": "Model did not return JSON.", "raw": text})
        try:
            return json.loads(text[start : end + 1])
        except json.JSONDecodeError as exc:
            raise HTTPException(status_code=502, detail={"message": "Model returned invalid JSON.", "raw": text}) from exc


@app.on_event("startup")
def startup() -> None:
    # 服务启动时预加载模型；首次加载可能需要下载模型，耗时会比较久。
    load_model()


@app.get("/health")
def health() -> dict[str, Any]:
    return {
        "status": "ok" if model is not None else "loading",
        "model_id": MODEL_ID,
        "model_dir": MODEL_DIR,
        "device_map": DEVICE_MAP,
        "cuda": torch.cuda.is_available(),
    }


@app.post("/chat")
def chat(req: ChatRequest) -> dict[str, Any]:
    """聊天接口：输入 messages，输出 assistant 回复。"""

    if not req.messages:
        raise HTTPException(status_code=400, detail="messages must not be empty.")

    messages = [message.model_dump() for message in req.messages]
    try:
        content, usage = _generate(messages, req.max_tokens, req.temperature, req.top_p)
    except Exception as exc:
        raise HTTPException(
            status_code=500,
            detail={
                "message": str(exc),
                "type": exc.__class__.__name__,
                "traceback": traceback.format_exc(limit=5),
            },
        ) from exc
    return {
        "model": MODEL_ID,
        "reply": content,
        "usage": usage,
    }


@app.post("/judge")
def judge(req: JudgeRequest) -> dict[str, Any]:
    """专业概率判断接口：输入历史对话和专业列表，输出每个专业的适合概率。"""

    conversation = "\n".join(f"{message.role}: {message.content}" for message in req.messages)
    majors = "\n".join(f"- {major}" for major in req.majors)
    judge_prompt = [
        {
            "role": "system",
            "content": (
                "你是专业选择评估助手。请根据学生此前对话内容，判断学生对输入专业类别的适合概率。"
                "只返回严格 JSON，不要使用 Markdown。概率范围为 0 到 1，所有输入专业都必须出现。"
            ),
        },
        {
            "role": "user",
            "content": (
                "此前对话：\n"
                f"{conversation}\n\n"
                "候选专业类别：\n"
                f"{majors}\n\n"
                "请按以下 JSON 格式返回：\n"
                '{"probabilities":{"专业A":0.0},"reason":"简短依据"}'
            ),
        },
    ]
    content, usage = _generate(judge_prompt, req.max_tokens, req.temperature, req.top_p)
    parsed = _extract_json_object(content)
    probabilities = parsed.get("probabilities")
    if not isinstance(probabilities, dict):
        raise HTTPException(status_code=502, detail={"message": "JSON missing probabilities object.", "raw": content})

    # 只返回用户输入过的专业，并把概率限制在 0 到 1。
    normalized = {}
    for major in req.majors:
        value = probabilities.get(major, 0)
        try:
            normalized[major] = max(0.0, min(1.0, float(value)))
        except (TypeError, ValueError):
            normalized[major] = 0.0

    return {
        "model": MODEL_ID,
        "probabilities": normalized,
        "reason": parsed.get("reason", ""),
         "usage": usage,
    }
