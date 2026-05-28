import json
import os
from pathlib import Path


MODEL_DIR = Path(os.getenv("MODEL_DIR", str(Path("models") / "Qwen2.5-1.5B-Instruct")))
SMALL_FILES = [
    "config.json",
    "generation_config.json",
    "tokenizer.json",
    "tokenizer_config.json",
    "vocab.json",
    "merges.txt",
]


def human(size: int) -> str:
    value = float(size)
    for unit in ("B", "KB", "MB", "GB", "TB"):
        if value < 1024 or unit == "TB":
            return f"{value:.1f}{unit}" if unit != "B" else f"{int(value)}B"
        value /= 1024
    return f"{value:.1f}TB"


def expected_shards() -> list[str]:
    index_path = MODEL_DIR / "model.safetensors.index.json"
    if not index_path.exists():
        return []
    data = json.loads(index_path.read_text(encoding="utf-8"))
    return sorted(set(data.get("weight_map", {}).values()))


def main() -> None:
    shards = expected_shards()
    local_shards = sorted(path.name for path in MODEL_DIR.glob("*.safetensors"))

    if shards:
        missing = [name for name in shards if not (MODEL_DIR / name).exists()]
        present = [name for name in shards if (MODEL_DIR / name).exists()]
    else:
        missing = []
        present = local_shards

    total_present = sum((MODEL_DIR / name).stat().st_size for name in present)
    missing_small = [name for name in SMALL_FILES if not (MODEL_DIR / name).exists()]

    print(f"Model directory: {MODEL_DIR.resolve()}")
    if shards:
        print(f"Weight files complete: {len(present)}/{len(shards)}")
    else:
        print(f"Weight files found: {len(local_shards)}")
        print("No model.safetensors.index.json found, so exact shard count is unknown.")
    print(f"Weight bytes present: {human(total_present)}")

    if missing:
        print("\nMissing weight files:")
        for name in missing:
            print(f"  - {name}")

    if missing_small:
        print("\nMissing tokenizer/config files:")
        for name in missing_small:
            print(f"  - {name}")

    if (shards and not missing and not missing_small) or (not shards and local_shards and not missing_small):
        print("\nModel download looks complete.")
    else:
        print("\nContinue with:")
        print("  python .\\download_model.py --max-workers 1")


if __name__ == "__main__":
    main()
