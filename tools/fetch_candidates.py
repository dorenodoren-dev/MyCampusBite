"""Download candidate food photos from Wikimedia Commons (free licenses) for review."""
import json, os, sys, time, urllib.error, urllib.parse, urllib.request

UA = {"User-Agent": "CampusBiteStudentProject/1.0 (github.com/dorenodoren-dev/MyCampusBite)"}
Q = json.load(open(sys.argv[1]))
OUT = sys.argv[2]
PER = int(sys.argv[3]) if len(sys.argv) > 3 else 4
os.makedirs(OUT, exist_ok=True)
meta = {}

def get(url, tries=6):
    for t in range(tries):
        try:
            req = urllib.request.Request(url, headers=UA)
            with urllib.request.urlopen(req, timeout=60) as r:
                return r.read()
        except urllib.error.HTTPError as e:
            if e.code == 429 and t < tries - 1:
                time.sleep(15 * (t + 1)); continue
            raise

for key, query in Q.items():
    params = {
        "action": "query", "format": "json", "generator": "search", "gsrnamespace": "6",
        "gsrsearch": f"filetype:bitmap {query}", "gsrlimit": "30", "prop": "imageinfo",
        "iiprop": "url|size|mime|extmetadata", "iiurlwidth": "1000",
    }
    try:
        data = json.loads(get("https://commons.wikimedia.org/w/api.php?" + urllib.parse.urlencode(params)))
    except Exception as e:
        print("ERR", key, e); continue
    pages = sorted((data.get("query", {}).get("pages", {}) or {}).values(), key=lambda p: p.get("index", 99))
    n = 0
    for p in pages:
        ii = (p.get("imageinfo") or [{}])[0]
        w, h = ii.get("width", 0), ii.get("height", 0)
        if ii.get("mime") != "image/jpeg" or w < 1000 or h < 650: continue
        ar = w / h
        if ar < 1.1 or ar > 2.0: continue
        em = ii.get("extmetadata", {})
        lic = em.get("LicenseShortName", {}).get("value", "")
        if not any(s in lic for s in ("CC", "Public domain", "PD")): continue
        n += 1
        name = f"{key}_{n}.jpg"
        try:
            open(os.path.join(OUT, name), "wb").write(get(ii["thumburl"]))
        except Exception as e:
            print("dl err", name, e); n -= 1; continue
        artist = em.get("Artist", {}).get("value", "")
        meta[name] = {"title": p["title"], "page": ii.get("descriptionurl"), "license": lic, "artist": artist}
        time.sleep(2.5)
        if n >= PER: break
    print(key, n)
json.dump(meta, open(os.path.join(OUT, "meta.json"), "w"), indent=1, ensure_ascii=False)
