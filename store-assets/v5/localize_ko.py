"""Writes shots-ko-KR.json only: Korean frame text on the English captures (the app has no Korean UI).
Render with _tools/storeshots/render.py shots-ko-KR.json."""
from make_json import build, save

# eyebrow, headline, subline, pills (same order as make_json.py)
FRAMES = [
    ("주유소 탱크 검척표", ["탱크 검척 cm를", "바로 리터로"], ["검척값을 입력하고 내 탱크의", "검척표에서 리터를 확인하세요."], ["계정 불필요", "검척표 앱 내장"]),
    ("검척표 21종 · 10~70 KL", ["내 탱크에 맞는", "검척표 찾기"], ["종이 검척표의 측정값 2개를 입력하면", "앱이 일치하는 검척표를 찾아 줍니다."], ["내 검척표와 꼭 대조하세요"]),
    ("오늘의 재고 보고", ["모든 탱크 재고를", "보고서 하나로"], ["탱크별 리터와 유종별 합계.", "복사하거나 WhatsApp으로 공유하세요."], []),
    ("올인원", ["탱크 검척에", "필요한 모든 것"], ["주유소 사장, 관리자, 직원을 위한 앱.", "검척표, 재고, 기록을 한곳에."], ["계정 불필요", "재고는 휴대폰에 저장"]),
    ("리터 → 검척값", ["리터를 입력하면", "검척값 확인"], ["탱크로리 하역 전후에 읽혀야 할", "검척값을 확인하세요."], []),
    ("내 검척표", ["내 탱크만 골라", "원하는 이름으로"], ["주유소에서 쓰는 검척표를 고르고", "탱크마다 유종 이름을 붙이세요."], []),
    ("재고 기록", ["지난 7일", "재고 돌아보기"], ["하루하루의 재고 보고서가 휴대폰에 저장됩니다.", "날짜를 열어 다시 공유하세요."], ["자동 저장"]),
    ("큰 숫자", ["밝은 곳에서도", "읽기 쉽게"], ["검척값과 리터를 1.5배 크게.", "라이트·다크 테마."], []),
]
TILES = [("검척값 → 리터", "87.4 같은 소수점 가능"), ("리터 → 검척값", "하역 전과 후"), ("검척표 21종", "10·15·20·50·70 KL"), ("오늘의 재고", "유종별 합계"),
         ("WhatsApp 보고", "재고를 텍스트로 공유"), ("재고 기록", "최근 7일"), ("남은 공간", "채움 %와 여유 리터"), ("내 탱크", "탱크별 이름 지정")]

cfg = build("en-US")
cfg["locale"] = "ko-KR"
cfg["feature"].update(eyebrow="주유소 탱크 검척표", headline=["탱크 검척 cm를", "바로 리터로"], subline="10~70 KL 탱크용 검척표 21종.",
                      chips=["재고 보고", "검척표 찾기", "계정 불필요"], lang="ko")
for s, (eyebrow, headline, subline, pills) in zip(cfg["shots"], FRAMES, strict=True):
    s.update(eyebrow=eyebrow, headline=headline, subline=subline, lang="ko")
    for p, text in zip(s["pills"], pills, strict=True):
        p["text"] = text
    if s.get("tiles"):
        s["tiles"] = [[t[0], *new] for t, new in zip(s["tiles"], TILES, strict=True)]
save(cfg, "shots-ko-KR.json")
