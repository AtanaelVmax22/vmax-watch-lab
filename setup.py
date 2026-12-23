#!/usr/bin/env python3
"""Instala o módulo local em um clone separado e fixado do SDK público."""
from pathlib import Path
import argparse
import subprocess
import sys

ROOT = Path(__file__).resolve().parent
REPO = "https://github.com/htangsmart/FitCloudPro-SDK-Android.git"
REV = "6031d10cd7f8c804cede89d3af42f8fca8908cf1"
BASE = Path("sample/app/src/main/java/com/topstep/fitcloud/sample2/ui")
ANCHOR = "        super.onViewCreated(view, savedInstanceState)"
MARKER = "// VMAX WATCH LAB: entrada local de diagnóstico"
INSERT = '''
        // VMAX WATCH LAB: entrada local de diagnóstico
        val vmaxLabButton = android.widget.Button(requireContext()).apply {
            text = "VMAX WATCH LAB • Diagnóstico"
            isAllCaps = false
            setTextColor(android.graphics.Color.WHITE)
            val density = resources.displayMetrics.density
            minHeight = (48 * density).toInt()
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(0xFF7542C8.toInt())
                cornerRadius = 12 * density
            }
            setOnClickListener {
                if (childFragmentManager.findFragmentByTag("vmax_watch_lab") == null) {
                    VmaxWatchLabDialog().show(childFragmentManager, "vmax_watch_lab")
                }
            }
        }
        val vmaxLabParams = android.widget.LinearLayout.LayoutParams(-1, -2).apply {
            val d = resources.displayMetrics.density
            setMargins((12*d).toInt(), (6*d).toInt(), (12*d).toInt(), (6*d).toInt())
        }
        viewBind.layoutContent.addView(vmaxLabButton, 1, vmaxLabParams)
'''

def run(*args, cwd=None, capture=False):
    return subprocess.run(args, cwd=cwd, check=True, text=True,
                          capture_output=capture).stdout

def patched_source(source: str) -> str:
    if MARKER in source:
        return source
    if source.count(ANCHOR) != 1:
        raise ValueError("A estrutura do DeviceFragment diverge da revisão validada. Não foi editada.")
    return source.replace(ANCHOR, ANCHOR + INSERT, 1)

def install(path: Path):
    if not path.exists():
        path.parent.mkdir(parents=True, exist_ok=True)
        run("git", "clone", "--no-checkout", REPO, str(path))
        run("git", "checkout", "--detach", REV, cwd=path)
    head = run("git", "rev-parse", "HEAD", cwd=path, capture=True).strip()
    if head != REV:
        raise ValueError(f"Revisão diferente: {head}. Use um clone separado na revisão {REV}.")
    fragment = path / BASE / "DeviceFragment.kt"
    overlay = path / BASE / "VmaxWatchLabDialog.kt"
    if not fragment.is_file():
        raise FileNotFoundError(fragment)
    source = fragment.read_text(encoding="utf-8")
    content = (ROOT / "overlay/VmaxWatchLabDialog.kt").read_text(encoding="utf-8")
    output = patched_source(source)
    if MARKER not in source:
        original = run("git", "show", f"HEAD:{(BASE / 'DeviceFragment.kt').as_posix()}", cwd=path, capture=True)
        if source.replace("\r\n","\n") != original.replace("\r\n","\n"):
            raise ValueError("DeviceFragment contém alterações locais. Nada foi sobrescrito.")
    elif output != source or INSERT.strip() not in source:
        raise ValueError("Patch anterior diferente do esperado. Não foi sobrescrito.")
    if overlay.exists() and overlay.read_text(encoding="utf-8") != content:
        raise ValueError("VmaxWatchLabDialog.kt já existe com conteúdo diferente. Nada foi sobrescrito.")
    overlay.write_text(content, encoding="utf-8", newline="\n")
    if output != source:
        fragment.write_text(output, encoding="utf-8", newline="\n")
    print("VMAX WATCH LAB instalado no código-fonte.")
    print("Abra esta pasta no Android Studio:", path / "sample")
    print("Pareie seu relógio no exemplo, abra Device > VMAX WATCH LAB e faça as consultas.")
    print("Não use os menus Local OTA, Factory Reset ou atualização de firmware.")

if __name__ == "__main__":
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--sdk-path", type=Path, default=ROOT / "FitCloudPro-SDK-Android")
    try:
        install(p.parse_args().sdk_path.resolve())
    except (OSError, ValueError, subprocess.CalledProcessError) as error:
        print("ERRO:", error, file=sys.stderr)
        sys.exit(1)
