# Qwen2.5 1.5B Local API

这个项目把 Hugging Face 模型 `Qwen/Qwen2.5-1.5B-Instruct` 包装成本地 API 服务。

当前只保留两个核心业务功能：

1. `/chat`：根据历史对话生成一条聊天回复。
2. `/judge`：根据聊天内容和输入的专业列表，判断每个专业的适合概率。

另外保留 `/health` 作为服务健康检查接口。

模型可以先下载到本地，也可以让 `transformers` 在首次启动时自动从 Hugging Face 下载到本机缓存。

## 1. 安装依赖

```powershell
python -m pip install -r requirements.txt
```

## 2. 下载模型

下载目录默认是 `models/Qwen2.5-1.5B-Instruct`。

```powershell
python .\download_model.py
```

也可以直接续传：

```powershell
hf download Qwen/Qwen2.5-1.5B-Instruct --local-dir .\models\Qwen2.5-1.5B-Instruct --max-workers 1
```

如果 Hugging Face 要求登录，先执行：

```powershell
hf auth login
```

检查模型是否完整：

```powershell
python .\check_model.py
```

## 3. 启动 API

```powershell
$env:MODEL_DIR="models/Qwen2.5-1.5B-Instruct"
uvicorn app:app --host 127.0.0.1 --port 8000
```

不设置 `MODEL_DIR` 或本地目录不存在时，服务会使用 `MODEL_ID`，由 `transformers` 自动下载到 Hugging Face 缓存后再本地推理：

```powershell
$env:MODEL_ID="Qwen/Qwen2.5-1.5B-Instruct"
Remove-Item Env:MODEL_DIR -ErrorAction SilentlyContinue
uvicorn app:app --host 127.0.0.1 --port 8000
```

## 4. 接口说明

### 4.1 聊天接口 `/chat`

用途：输入历史对话，返回一条助手回复。

```powershell
Invoke-RestMethod `
  -Uri http://127.0.0.1:8000/chat `
  -Method Post `
  -ContentType "application/json" `
  -Body '{
    "messages": [
      {"role": "system", "content": "你是一个耐心的教育助手。"},
      {"role": "user", "content": "请用苏格拉底式提问帮我理解二次函数。"}
    ],
    "max_tokens": 512,
    "temperature": 0.7
  }'
```

返回示例：

```json
{
  "model": "Qwen/Qwen2.5-1.5B-Instruct",
  "reply": "当然可以。我们先从一个问题开始：你觉得二次函数图像为什么会是一条抛物线？",
  "usage": {
    "prompt_tokens": 42,
    "completion_tokens": 31,
    "total_tokens": 73
  }
}
```

### 4.2 专业概率判断接口 `/judge`

用途：输入历史聊天内容和候选专业列表，返回每个专业的适合概率。

```powershell
Invoke-RestMethod `
  -Uri http://127.0.0.1:8000/judge `
  -Method Post `
  -ContentType "application/json" `
  -Body '{
    "messages": [
      {"role": "user", "content": "我喜欢数学和写代码，但不太喜欢背诵。"},
      {"role": "assistant", "content": "你更喜欢抽象推理、工程实现，还是和人沟通？"},
      {"role": "user", "content": "我更喜欢抽象推理和工程实现。"}
    ],
    "majors": ["计算机科学与技术", "临床医学", "法学", "数学与应用数学"],
    "max_tokens": 512
  }'
```

返回示例：

```json
{
  "model": "Qwen/Qwen2.5-1.5B-Instruct",
  "probabilities": {
    "计算机科学与技术": 0.86,
    "临床医学": 0.22,
    "法学": 0.18,
    "数学与应用数学": 0.78
  },
  "reason": "用户表现出较强的数学、编程、抽象推理和工程实现兴趣，因此更适合计算机和数学相关专业。",
  "usage": {
    "prompt_tokens": 180,
    "completion_tokens": 90,
    "total_tokens": 270
  }
}
```

### 4.3 健康检查 `/health`

用途：确认服务是否启动、模型是否加载、CUDA 是否可用。

```powershell
Invoke-RestMethod `
  -Uri http://127.0.0.1:8000/health `
  -Method Get
```

## 硬件说明

当前默认模型是 1.5B，比 8B 模型更适合 8GB 显存机器。`device_map=auto` 会尽量把模型放到可用设备上。

如果仍然显存不足，可以用 CPU 模式启动：

```powershell
$env:DEVICE_MAP="cpu"
$env:TORCH_DTYPE="float32"
uvicorn app:app --host 127.0.0.1 --port 8000
```
# AIchat
