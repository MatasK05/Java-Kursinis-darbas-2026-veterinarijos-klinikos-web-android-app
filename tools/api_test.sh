#!/bin/sh
# end-to-end API check; backend must run on localhost:8080 (ideally on the test DB, it creates data)
# usage: sh tools/api_test.sh   (needs curl and python on PATH)
OUT="$(cd "$(dirname "$0")" && (pwd -W 2>/dev/null || pwd))/out"; mkdir -p "$OUT"
B=http://localhost:8080/api
J='Content-Type: application/json'
req() { # method url token body
  if [ -n "$4" ]; then curl -s -w ' [%{http_code}]' -X "$1" "$B$2" -H "$J" -H "Authorization: $3" -d "$4"; else curl -s -w ' [%{http_code}]' -X "$1" "$B$2" -H "Authorization: $3"; fi; echo; }
tok() { curl -s -X POST $B/auth/login -H "$J" -d "{\"username\":\"$1\",\"password\":\"Demo12345!\"}" | python -c "import sys,json; print(json.load(sys.stdin)['token'])"; }
echo "--- login bad password / blocked / manager on phone"
req POST /auth/login "" '{"username":"demo_jonas","password":"blogas"}'
req POST /auth/login "" '{"username":"demo_blokuotas","password":"Demo12345!"}'
req POST /auth/login "" '{"username":"demo_vadovas1","password":"Demo12345!"}'
JONAS=$(tok demo_jonas); IEVA=$(tok demo_ieva); RASA=$(tok demo_rasa)
echo "--- no token"; req GET /pets ""
echo "--- me"; req GET /me "$JONAS"
echo "--- pets"; req GET /pets "$JONAS" | cut -c1-200
echo "--- create pet"; req POST /pets "$JONAS" '{"name":"Testukas","species":"DOG","size":"SMALL","breed":"Taksas","birthday":"2023-01-05"}'
echo "--- invalid pet"; req POST /pets "$JONAS" '{"name":"","species":"DOG","size":"SMALL"}'
echo "--- search CAT sorted by price"; req GET "/services/search?species=CAT&sort=PRICE" "$JONAS" | python -c "import sys; t=sys.stdin.read(); import json; d=json.loads(t[:t.rfind(' [')]); print([ (s['name'],s['price']) for s in d])"
echo "--- search distance sort, max 20km"; req GET "/services/search?maxDistanceKm=20&sort=DISTANCE" "$JONAS" | python -c "import sys,json; t=sys.stdin.read(); d=json.loads(t[:t.rfind(' [')]); print([(s['name'],round(s['distanceKm'],1)) for s in d])"
echo "--- search rating>=4.5 by rating"; req GET "/services/search?minRating=4.5&sort=RATING" "$JONAS" | python -c "import sys,json; t=sys.stdin.read(); d=json.loads(t[:t.rfind(' [')]); print([(s['name'],s['rating']) for s in d])"
NEXT=$(python -c "import datetime as d; t=d.date.today()+d.timedelta(days=21); t+=d.timedelta(days=(7-t.weekday())%7 or 7); print(t)")
echo "--- slots for service 1 on $NEXT"; req GET "/services/1/slots?date=$NEXT" "$JONAS" | cut -c1-300
SLOT=$(curl -s "$B/services/1/slots?date=$NEXT" -H "Authorization: $JONAS" | python -c "import sys,json; print(json.load(sys.stdin)[0]['start'])")
echo "--- book $SLOT"; RES=$(req POST /reservations "$JONAS" "{\"petId\":1,\"serviceId\":1,\"start\":\"$SLOT\",\"notes\":\"per API\"}"); echo "$RES" | cut -c1-250
RID=$(echo "$RES" | python -c "import sys,json; t=sys.stdin.read(); print(json.loads(t[:t.rfind(' [')])['id'])")
echo "--- other owner sees it?"; req GET /reservations/$RID "$IEVA"
echo "--- owner confirms (should 403)"; req PUT /reservations/$RID/status "$JONAS" '{"status":"CONFIRMED"}'
CT=$(curl -s "$B/reservations/$RID" -H "Authorization: $JONAS" | python -c "import sys,json; print(json.load(sys.stdin)['employeeName'])"); echo "caretaker: $CT"
echo "--- chat send + list"; req POST /reservations/$RID/messages "$JONAS" '{"text":"Labas, ar viskas gerai?"}' | cut -c1-200
echo "--- review on pending (400)"; req POST /reservations/$RID/reviews "$JONAS" '{"rating":5,"comment":"x"}'
echo "--- company 1 profile"; req GET /companies/1 "$JONAS" | cut -c1-200
echo "--- comment tree"; req GET /companies/1/comments "$JONAS" | python -c "
import sys,json; t=sys.stdin.read(); d=json.loads(t[:t.rfind(' [')])
def p(n,depth):
  print('  '*depth+n['authorName']+': '+n['text'])
  for r in n['replies']: p(r,depth+1)
for n in d: p(n,0)"
echo "--- reply"; req POST /companies/1/comments "$IEVA" '{"text":"Atsakymas per API","parentId":1}' | cut -c1-150
echo "--- caretaker rasa reservations"; req GET /reservations "$RASA" | python -c "import sys,json; t=sys.stdin.read(); d=json.loads(t[:t.rfind(' [')]); print([(r['id'],r['statusLabel'],r['unread']) for r in d])"
echo "--- rasa schedule"; req GET /schedule "$RASA" | cut -c1-200
echo "--- photo upload too big"; python -c "import base64,json; open(r'$OUT/big.json','w').write(json.dumps({'fileName':'a.jpg','base64':base64.b64encode(b'x'*800000).decode()}))"; curl -s -w ' [%{http_code}]' -X POST "$B/reservations/1/photos" -H "$J" -H "Authorization: $RASA" --data @"$OUT/big.json"; echo
echo "--- photo upload ok"; python -c "import base64,json; open(r'$OUT/small.json','w').write(json.dumps({'fileName':'a.jpg','base64':base64.b64encode(b'\xff\xd8\xff'+b'x'*1000).decode()}))"; curl -s -w ' [%{http_code}]' -X POST "$B/reservations/1/photos" -H "$J" -H "Authorization: $RASA" --data @"$OUT/small.json"; echo
echo "--- report r1"; req GET /reservations/1/report "$RASA"
echo "--- logout then use"; req POST /auth/logout "$IEVA"; req GET /pets "$IEVA"
