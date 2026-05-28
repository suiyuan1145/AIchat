import argparse
import os
from pathlib import Path

from huggingface_hub import snapshot_download


DEFAULT_MODEL_ID = "Qwen/Qwen2.5-1.5B-Instruct"
DEFAULT_MODEL_DIR = Path("models") / "Qwen2.5-1.5B-Instruct"


def main() -> None:
    parser = argparse.ArgumentParser(description="Download EduChat model from Hugging Face.")
    parser.add_argument("--model-id", default=os.getenv("MODEL_ID", DEFAULT_MODEL_ID))
    parser.add_argument("--local-dir", default=os.getenv("MODEL_DIR", str(DEFAULT_MODEL_DIR)))
    parser.add_argument("--revision", default=os.getenv("MODEL_REVISION", "main"))
    parser.add_argument(
        "--token",
        default=os.getenv("HF_TOKEN"),
        help="Optional Hugging Face token. You can also run `hf auth login` first.",
    )
    parser.add_argument("--max-workers", type=int, default=8)
    args = parser.parse_args()

    local_dir = Path(args.local_dir).resolve()
    local_dir.mkdir(parents=True, exist_ok=True)

    print(f"Downloading {args.model_id}@{args.revision}")
    print(f"Target directory: {local_dir}")
    snapshot_download(
        repo_id=args.model_id,
        revision=args.revision,
        local_dir=str(local_dir),
        token=args.token,
        max_workers=args.max_workers,
    )
    print("Download complete.")


if __name__ == "__main__":
    main()
