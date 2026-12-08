import ctypes, os, sys, glob
emu = os.path.join(os.environ["LOCALAPPDATA"], "Android", "Sdk", "emulator")
for folder in ["lib64", r"lib64\qt\lib", r"lib64\gles_swiftshader", r"lib64\vulkan", ""]:
    os.add_dll_directory(os.path.join(emu, folder))
names = sorted(glob.glob(os.path.join(emu, "lib64", "qt", "lib", "*.dll"))) + sorted(glob.glob(os.path.join(emu, "lib64", "*.dll")))
for path in names:
    try:
        ctypes.WinDLL(path)
    except OSError as error:
        print("FAIL", os.path.basename(path), error)
print("checked", len(names))
