import json, re, sys, urllib.request, urllib.error
sys.stdout.reconfigure(encoding="utf-8")
text = open(sys.argv[1], encoding="utf-8").read()
variables = dict(re.findall(r"^@(\w+) = (.+)$", text, re.M))
store = {}
def fill(value):
    return re.sub(r"\{\{(\w+)\}\}", lambda m: str(store.get(m.group(1), variables.get(m.group(1), m.group(0)))), value)
for block in text.split("\n### ")[1:]:
    title, _, rest = block.partition("\n")
    script = ""
    if "> {%" in rest:
        rest, _, script = rest.partition("> {%")
    lines = rest.strip().split("\n")
    method, url = lines[0].split(" ", 1)
    headers = {}
    index = 1
    while index < len(lines) and lines[index].strip():
        key, _, value = lines[index].partition(":")
        headers[key.strip()] = fill(value.strip())
        index += 1
    body = "\n".join(lines[index:]).strip()
    data = fill(body).encode("utf-8") if body else None
    request = urllib.request.Request(fill(url), data=data, method=method, headers=headers)
    try:
        response = urllib.request.urlopen(request)
        status, raw = response.status, response.read()
    except urllib.error.HTTPError as error:
        status, raw = error.code, error.read()
    try:
        parsed = json.loads(raw) if raw else None
    except ValueError:
        parsed = None
    result = ""
    for name, path in re.findall(r'client\.global\.set\("(\w+)", response\.body([^)]*)\)', script):
        value = parsed
        for part in re.findall(r"\[(\d+)\]|\.(\w+)", path):
            value = value[int(part[0])] if part[0] else value[part[1]]
        store[name] = value
    for expected in re.findall(r"response\.status === (\d+)", script):
        result += " OK" if status == int(expected) else " FAIL(expected %s)" % expected
    short = raw.decode("utf-8", "replace")[:90].replace("\n", " ")
    print("[%d]%s %s | %s" % (status, result, title, short))
