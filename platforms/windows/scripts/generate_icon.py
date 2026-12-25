from pathlib import Path
from PIL import Image

# Generate only a Windows-specific derivative; the official source asset is never modified.
source = Path("../web/public/brand/tarhal-logo-original.webp")
output = Path("src-tauri/icons/icon.ico")
output.parent.mkdir(parents=True, exist_ok=True)

if not source.is_file():
    raise FileNotFoundError(f"Official Tarhal logo not found: {source}")

with Image.open(source) as original:
    logo = original.convert("RGBA")
    canvas_size = 256
    margin = 12
    scale = min((canvas_size - 2 * margin) / logo.width,
                (canvas_size - 2 * margin) / logo.height)
    resized_size = (max(1, round(logo.width * scale)),
                    max(1, round(logo.height * scale)))
    resized = logo.resize(resized_size, Image.Resampling.LANCZOS)
    canvas = Image.new("RGBA", (canvas_size, canvas_size), (0, 0, 0, 0))
    position = ((canvas_size - resized_size[0]) // 2,
                (canvas_size - resized_size[1]) // 2)
    canvas.alpha_composite(resized, position)
    canvas.save(
        output,
        format="ICO",
        sizes=[(16, 16), (24, 24), (32, 32), (48, 48),
               (64, 64), (128, 128), (256, 256)],
    )

with Image.open(output) as generated:
    if generated.format != "ICO":
        raise RuntimeError("Generated Windows icon is not a valid ICO file")
