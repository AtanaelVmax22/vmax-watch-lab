"""Interpretação offline preliminar; não comunica com o relógio."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

def table(value, skip=0):
    raw = bytes.fromhex(value.replace("-", " "))
    if len(raw) <= skip:
        raise ValueError("Tabela vazia")
    count = raw[skip]
    data = raw[skip+1:]
    if len(data) != count * 6:
        raise ValueError(f"Tabela inválida: {count} entradas, {len(data)} bytes")
    return {int.from_bytes(data[i:i+2], "little"): int.from_bytes(data[i+2:i+6], "little")
            for i in range(0, len(data), 6)}

if __name__ == "__main__":
    data = json.loads((ROOT/"dados-btalk3-plus.json").read_text())
    reads = data["leituras_hex"]
    versions = table(reads["FFE0"], 1)
    sizes = table(reads["FFF4"])
    print("Interpretação preliminar (versões compactadas e seções; não espaço livre):")
    for image_id, version in versions.items():
        size = sizes.get(image_id)
        print(f"0x{image_id:04X}  versão bruta=0x{version:08X}  seção={size/1024:g} KiB" if size is not None
              else f"0x{image_id:04X}  versão bruta=0x{version:08X}  seção=não informada")
