# Changelog

闁哄牜鍓熼妴宥夋儎椤旂偓鐣遍柟纰樺亾闁哄牆顦甸崳鍝ユ啺娴ｇ缍侀柡鍥ㄦ綑濞煎海鎷嬮弶璺ㄧЭ闁革负鍔嶉婵嬪棘閸ワ附顐藉☉鎿冨幑閳?

闁哄秶鍘х槐锟犳焼闂堟稒鍎?[Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/)闁?
闁绘鐗婂﹢浼村矗閻戞垝绱ョ€?[閻犲浂鍘虹粻鐔煎礌閺嶎偄顣奸柡鍫㈡偠(https://semver.org/lang/zh-CN/)闁挎稑婀痚mVer闁挎稑顦埀?

## [Unreleased]

## [5.3.6] - 2026-08-23

### Fixed

- Preserve the task composer draft and block duplicate submissions until task creation succeeds.
- Make the clear-completed action explicitly describe its all-date scope and report the actual deleted count.
- Replace destructive subtask pseudo-editing with inline updates that retain text when a request fails.
- Use Asia/Shanghai date keys consistently and preserve calendar date/tag navigation through URL queries.

## [5.3.5] - 2026-07-14

### Fixed
- Keep the desktop registration form scrollable inside the clipped paper card so its submit and return-to-login controls remain reachable.


## [5.3.4] - 2026-07-14

### Changed
- Redesign the login and registration page around the “今天，也向前一步” island-sunset direction while preserving the existing authentication, validation, password-reset, invite-code, and routing behavior.
- Serve versioned AVIF/WebP login scenery from Qiniu CDN with preload, immutable caching, and a network-independent solid-color fallback.

### Fixed
- Keep the scroll seal outside the clipped paper-card layer so it renders fully on desktop and mobile without horizontal overflow.

## [5.3.3] - 2026-07-13

### Changed
- Redesign the login and registration experience as the portal-aligned Island Training Log while preserving the existing auth-server protocol, validation, invite-code, password-reset, and post-login flows.
- Add responsive and reduced-motion treatment for the new code-native manga/island scene.
## [5.3.2] - 2026-06-25

### Changed
- Package local build artifacts for production deployment and run backend/frontend containers from the installed release directory.
- Skip post-deploy production verification by default, matching the current release rule.

### Fixed
- Make `deploy.ps1` remote staging cleanup work when the incoming directory is empty under zsh.

## [5.3.1] - 2026-06-25

### Changed
- Update project deployment rule: skip local tests and production health/API verification by default; deploy code changes directly to production unless testing is explicitly requested.

## [5.3.0] - 2026-06-25

### Added
- Add per-user random pick pool for code entries like `SSNI-671`, with parsing, dedupe, non-repeating random selection, and pool refresh.
- Add `random_pick_items` table and Flyway migration `V5_3__random_pick_items.sql`.
- Add `/random-pick` frontend page and `/random-picks` backend API.

### Changed
- Regenerate OpenAPI JSON and frontend generated TypeScript SDK for the random pick API.
## [5.2.0] - 2026-06-21

### Changed
- 濞戞挸顑囬崵搴☆嚗椤旇绻嗛柣鈺冾焾閸櫻囧礉閻旇鍘村☉鎾抽缁ㄦ儳顕ｉ崘顭戝悅闁规挳顥撻顒勫礂閵夈儱缍撻柨娑樿嫰閸ㄥ綊姊介妶鍛絾濞村吋顨呰ぐ?閻忓繐绻掗埢鍏兼償?H5 缂備焦鍨甸悾楣冨Υ娴ｅ憡绀€閻犲鍟ㄩ埀顑挎祰椤撳綊姊奸崨顓熷闁圭粯鍔欓崯瀣煣閹规劗鐔呴柨娑樺缁绘岸鎮?auth-server 閻犳劧绠戣ぐ璺ㄢ偓闈涙閻栨粍绋夋繝姘嚑閻犱警鍨埀?- 閻炴稏鍎电紞鍫ユ偨閻斿爼鐛撻柛娆樺灥閹峰嘲鈹冮姘岛閻㈩垰鍟稉宥夋偠閸☆厾绐梎/api/health` 閺夆晜鏌ㄥú?version/commit/tag/buildTime闁挎稑鑻ぐ鍌滄暜閸愩劌鐦堕柟鐓庢惈閻?`RELEASE.txt`闁挎稑鐭傞崕瀵哥磾閺屻儳甯涢悹浣靛€栫€氬棛绱掑┑濠傚闁哄秵鍨甸幏浼村嫉?tag 濞存籂鍛挅闁?- 闁告艾鐗嗛懟鐔衡偓鐟邦槸閸欏繘宕濋悩鍙夌ゼ濞戞挸娴峰▍銉ㄣ亹閺囶潿鈧寮婚弬鍨嚙闁衡偓閻熸澘袟闁挎稑鐬奸弫鎾寸瑜旈崕瀵哥磾閼碱剛鍩犲☉鎾亾闁糕晞妗ㄧ花顒€顔忛崣澶婄倒濞存嚎鍊戦埀顑跨閸戯繝骞?tag 闁?`v5.2.0` 濞存籂鍛挅闁?
## [5.0.0] - 2026-06-14

### Security
- 闁哄倸娲ｅ▎銏＄▔婵犱胶鐐婇柟绋款樀閻＄喖寮敮顔剧magic bytes闁挎稑顦伴悧搴㈩殽瀹€鈧﹢锛勨偓鍦仜濞存﹢鎮ч崶鈺勵潶闁搞劌顑戠槐婵嬫媰閻ｅ本纾搁柟纰樻櫅閻秹宕ュ鍥ㄦ殸濡ょ姴鐭侀惁澶愬触鎼达絾鐣?MIME 闁告瑥绉电敮褰掓晬鐏炶偐鐟濋柛鎰С娣囧﹥绂掔拠宸悅闁规挳顥撻?`Content-Type` 闁告粌鑻敮顐ｆ叏鐎ｎ偅鐎ù鐘烘硾閹洟鏁嶇仦鐐缓缂備焦绻€閸氬鎲楅崨顔界€ù鐘烘硾椤曢亶鎳涚€靛憡鐣遍悗娑櫭崑宥夊垂?XSS闁?
- 濞戞挸锕ｇ槐鑸靛緞鏉堫偉袝闂佹寧鐟ㄩ銈嗙┍閳╁啩绱栭柤纾嬮哺閺呴亶鏁嶇仦鑲╊伌闁绘绋戦幖閿嬫償閺傚墽绉?闁割偄妫欓悥銈嗙閸涱厼寮抽柡鍐﹀劚缁绘棃鏁嶇仦绛嬪殸濠㈣埖鐗炵换鎴﹀炊閻愯　鍋撳杈ㄦ殢闁哄倸娲﹂、宥夊Υ?
- 闂傚嫭鍔栫粊锕傚箥閳轰胶娼旈柛鎺楊暒缁楀倹瀵奸悪鍛30/min闁挎稑顦埀顑垮灑resign闁?20/min闁挎稑顦埀顑胯SE ticket闁?0/min闁挎稑顦埀?
- 鐎甸偊鍠曟穱濠囧炊閻愬墎娈跺褏鍋涙慨鐐哄籍閸洘锛熼柟纾嬫珪閺屽﹥銇斿鍐唺闁哄稄绻濋悰娆撴晬閸?00s闁挎稑顦粭?nonce 闁告ê顭烽崳鎼佹晬瀹€鍕╂慨婵勫灩濞叉牜鎷崘顔兼闁衡偓娣囨墎鍋?
- presign 鐟滅増甯掗惈姗€寮介敓鐘靛矗闁衡偓闁稖绀嬮柟?`objectKey` 缂侇喖澧介垾姗€宕犺ぐ鎺戝赋闁挎稑鏈粔鐑芥⒔?URL 缂傚倹鐗滈悥婊冾啅椤旇偐纾介悹鍥跺灠閸ㄤ粙濡?
- JWKS 閻熸瑦甯熸竟濠囧及閻樿尙娈搁柛鏃傚Х濞呇囧触瀹ュ懎绀嬮柨娑樻締ser/admin/guest闁挎稑顧€缁辨繃娼婚崶銊﹀Б闁?role 闂傚啳灏粔娲级閸愶腹鍋?

### Changed
- 闁稿繈鍔庨悵顖炲礆閸ャ劌搴?HTTPS闁挎稒鑹炬晶鐘电博?Nginx 缂備礁鐗婇?TLS闁?43 + HTTP/2 + HSTS闁挎稑顧€缁?0 缂佹棏鍨拌ぐ娑欑閸涱厺绮?ACME 濡ょ姴鐭侀惁澶嬬▔?301 閻犲搫鐤囧ù鍡涙晬濮诡枙RS闁靛棔姊梐uth.issuer-uri`闁靛棔姊梖rontend-base-url` 濮掓稒顭堥濠氬磹閸忓吋鏆☉?`https://todo.5vvvl.top`闁挎稒绋戦幃妤冪博椤栨碍鍎欓柣?`forward-headers-strategy`闁靛棗鍊界缓鑲╃矓缂佹﹩鍔勫Δ鐘€涢～?`HTTPS_MIGRATION.md`闁?

## [4.4.6] - 2026-06-05

### Fixed
- 闁搞儱澧芥晶鏍ㄧ▔瀹ュ棙鈻旂紒鈧悜妯煎闁搞儳濮抽幈銊﹀緞瀹ュ繒绐梎application-prod.yml` CORS 闁谎嗘閹洟宕￠弴鐐差潱闁?`https://5vvvl.top,https://*.5vvvl.top`闁靛棗鍊归婵嬪礈瀹ュ鍋撳宕囩畺闁哄倹婢橀悡娆撳触?`todo.5vvvl.top` 閻犱礁娼″Λ鍫曞籍鐠佸湱绀夋繛鏉戠箺椤秹宕抽妸銉﹀€辨繝?POST `/files/presign` 闁圭厧鎼悽?Origin header闁挎稑鐭侀～?Spring Security 濞?`403 Invalid CORS request` 闁归攱甯炵划鐑芥晬閸у澆rl 濞戞挸绉撮悽?Origin 闁轰礁鎳忓Λ銈呪枖閺囩儐妲婚柣婊冨簻缁辨岸鏁嶇仦绛嬪殼闁?OssImage 闁搞儳鍋ら埀顑藉亾闁告帗婢橀妵鎴﹀极閸垺鐣遍柡鍐勫倻顏撮柣妤佺☉閻撴瑩宕ュ鍐ｅ亾娴ｅ憡绂堥柣妤€娲╅ˉ鍥ь嚕閳ь剟濡?

### Changed
- `OssImage` presign 濠㈡儼绮剧憴锕傚触鎼淬垹鐦?1s/3s/6s 闂侇偀鍋撻梺顒€娼￠崳鍝ユ嫚閺囶亞绀勯柛?3 婵炲棌妲勭槐姘舵晬瀹€鈧紞澶岀磼濠婂嫬顫嶉柛鏂诲妽閸ㄣ劑宕ユ惔锝庝紓闁活収鍘藉▓蹇涙煂瀹ュ懏鍎欏☉鎾崇Т閸熲偓閻庝絻澹堥崵褍顫濋梹鎰暯閻熶礁鍊稿ù姗€鏁嶇仦钘夎闁煎浜濋崜銈夊籍閻樼粯浠橀柛鎺楁敱閺屽﹪濡?

## [4.4.5] - 2026-06-05

### Fixed
- SSE 閻庡湱鍋炲鍌炲箳閵娾斁鍋撴担閿嬪弿濠㈣泛绋勭槐鐧璖seController` 闁衡偓闁稖绀嬪ù鍏济崢娑㈡偨?`JwtDecoder` 濡ょ姴鐭侀惁?RS256 token闁挎稑娼妘th-server 闁活潿鍔嶉崺娑㈡晬婢舵稓绀夐梻鍕Ф妤犲洦绌卞┑鍫熸畬 HS256 閻犱警鍨扮欢鐐烘晬閸繀绨冲ǎ鍥风磿濞呫儴銇愰弴鐐叉倯閻庡湱娅㈢槐姘舵晬濞戞鍙忓璺虹Т婢х娀骞嶉埀顒勫嫉?auth-server 闁活潿鍔嶉崺?SSE 閺夆晝鍋炵敮鎾箰娴ｈ櫣鏁?401闁挎稑鑻悿鍕籍閼稿灚绾柡鍌涙緲閻ｎ剟宕楅妸銉ｄ杭闁轰礁鐗勯埀?

## [4.4.4] - 2026-06-05

### Fixed
- 缂佸顭峰▍?nginx `pv` cookie 闂傚倹鎮傚Λ顒勬晬鐎瑰车odo.5vvvl.top` 閻庝絻顫夋晶宥夊嫉婢跺寒鍟忛悗骞垮灮濞插潡骞掗妷銉ヨ閻犱礁娼″Λ鍫曟晬鐏炶偐鐟濋柛鎰Ч閸ｅ摜鈧鑹鹃幃婊堝礆?`5vvvl.top`闁?

## [4.4.3] - 2026-06-05

### Fixed
- 濞ｅ浂鍠栭ˇ鑼偓娑欙耿閸ｆ椽宕堕崜褍顣?URL 濞达綀娉曢弫銈嗘交閸ャ劍鍩傚☉鎾冲暟婢ф澘霉鐎ｎ厾妲搁柛鈺冨枎閹洟鏁嶉崸鍒猟-bkt.clouddn.com`闁挎稑顦閬嶆嚊?`ERR_CONNECTION_CLOSED` 闁汇劌瀚板Λ鑸碉紣濮楀牏绐梎generatePresignedUrl` 濞寸姴楠搁悺銊╂煂?URL 濞戞搩鍘借ぐ渚€宕?key闁挎稑鐬奸弫銈堛亹閹惧啿顤呴梺鏉跨Ф閻ゅ棝宕洪悢閿嬪€抽梺鎻掔Т缂傛捇宕ユ惔銈囩闁搞儳鍋熼鐑藉触瀹ュ鎳犻柟鎭掑劵缁辨繈宕楅悡搴晣濞寸姷绮崜浼村籍瑜嶉悡娆撳触瀹ュ啠鍋?
- `application-prod.yml` 濞?`base-url` 閻庢稒顨嗛宀勫即鐎涙﹩鍔€濞?`domain`闁挎稑鐭佽棢闁?`presign-expire-seconds`闁?600s闁挎稑顦埀?
- `OssConfig` 闁哄倹婢橀·?`presignExpireSeconds` 閻庢稒顨嗛宀勫Υ?

## [4.4.2] - 2026-06-05

### Changed
- 闁哄倸娲ｅ▎銏⑩偓娑櫭崑宥嗙?AWS S3 SDK 闁告帒娲﹀畷鏌ュ礆妫颁胶顏撮柣妤佺◥缁垶宕㈤悢鐑樻櫢 SDK闁挎稑娼縤niu-java-sdk 7.19.0闁挎稑顦埀?
- OSS 闂佹澘绉堕悿鍡欌偓娑欘殕椤斿瞼绱掗悢鍓侇伇濞?`app.oss.{access-key,secret-key,bucket,domain,prefix}`闁挎稑鐭傞埀顒佷亢缁诲啴鎮抽姘兼殧闁告瑦锕㈤崳?`OSS_ACCESS_KEY`闁靛棔姊桹SS_SECRET_KEY`闁靛棔姊桻INIU_BUCKET`闁靛棔姊桻INIU_DOMAIN`闁靛棔姊桻INIU_PREFIX` 婵炲鍔岄崣鍡涘Υ?
- bucket 闁稿浚鍓欑槐鎴犳嫚娴兼瑧绀夐柡鍌氭矗濞嗐垻鎷嬮崸妤侊紪闁衡偓闁稖绀嬮柣鈺佺摠鐢瓨娼婚弬鎸庣 CDN 闁稿浚鍓欑槐?URL闁挎稑娼塰ttps://img.5vvvl.top/闁炽儺娉﹂柨娑橆檧缁辨繄绮旀繝姘彑濡澘瀚鐑藉触瀹ュ鍋撻弰蹇曞竼闁?

### Fixed
- nginx pv 闂傚倹鎮傚Λ顒勬煂瀹ュ懐鏆伴柛姘灥濠€鎾锤閳ь剚绂?`http://115.190.233.2/` 闁哄洤鐡ㄩ婊勭▔?`https://5vvvl.top/`闁?

## [4.4.1] - 2026-05-28

### Fixed
- Route uploaded OSS images through backend `/files/presign` before rendering, so task attachments, user avatars, and anime covers no longer depend on the temporary Qiniu test domain being browser-accessible.
- Extend `/files/presign` ownership checks to allow the current user's task images, avatar image, and non-deleted anime cover images.

## [4.4.0] 闁?2026-05-26

### Added
- 閺夆晜鍔曟慨鈺冪尵鐠囪尙鈧兘宕氶崱娆掝潶闁挎稒纰嶉弻濠冩櫠?`sport_type` 閻庢稒顨嗛宀勫椽?`upgrade-v4.5.sql`闁挎稑濂旈幑銏ゅ礉鎺抽埀顑跨劍鑶╅柡澶庯骏閳ь兛绀侀ˇ鏌ュ礆闊祴鍋撴担鍓插殼闁稿繈鍎遍閬嶅礄閸濆嫭瀚?CSV 閻庣數鍘ч崵顓㈠锤閸ワ妇绠介柣锝嗙懆缁诲秹宕濋妸銉ョ€荤紒顐＄串缁辨繄绱掗悢娲诲悁濡炪倕鐏氶弻濠冩櫠閻愬墎绠ラ柛鏂诲妿鐞氼偊宕圭€ｎ亜鐎婚悽顖氬暔閳?
- 闁哄啨鍎卞鑽ゆ喆閸℃绂堟鐐茬摠濠€鈧煫鍥跺亰閳ь剛鍠曢悜锔芥姜椤掑﹦绐梎CalendarView.vue` 濡炪倕鐖奸崕鎾棘閺夋鏉绘鐐电節閸?闁哄牆鐗撻埀顒€顦扮€氥劑宕抽…鎺旂闁告瑯鍨冲ú鍧楀箳閵夈劎鍎查弶鐑嗗墮閸╁矂骞愰崶褏鏆伴柡鍫濈墔閸炪倝濡?
- 濞寸姾顕ф慨鐔煎绩椤栨稑鐦?`priority` 濞村吋锚閸樻稓鐥閹?`sort_order` 闁归潧顑呮慨鈺呭箳閹烘垹纰嶉柨娑欑洴椤╃粯銇勯崗鍛婂床闁告柡鈧啿骞㈤柡鍕⒔閵囨碍瀵煎Ο鍝勫弗缂佺嫏鍐珯闁衡偓椤栨稑鐦柛姘湰濡晠寮甸悢宄版暥闁归攱鐗楃€氬潡骞掗幒鎴犵闁?
- 濞寸姾顕ф慨鐔煎炊閻愬瓨鏆紒鏃€鐟辩槐浼村礆閻樼粯鐝熼弶鈺傜☉閸欏棝宕堕悙瀛樻毆缂佹梹鐟辩槐婵嬪矗椤栨稐鍒掑璺虹▌缁遍亶寮ㄩ娑樼槷闁归潧顑呮慨鈺併€掗崨顖楁晞闁挎稑鑻懟鐔兼偨鏉堫偆娈堕幖杈剧畱濞呮帒銆掗崨顖涘€?30 濠㈠灈鏅涙晶鐘诲礆閻樼粯鐝熼柣銊ュ閹广垽宕濋垾鍐叉尋闁稿繐鐤囨禒鍫ュ极閻楀牆绁﹂柕?
- 婵☆垪鍓濆妯盒掕箛鏃€锛夐柤濂変簻婵晠鎮介悢绋跨亣閻犲鍟€规娊鏁嶅顓犳Ж濠?00:05 濞戞挾鍎ゆ晶宥夊嫉婢跺﹥鍎欓柣顫妿閺併倝骞嬫搴㈡櫢闁瑰瓨鍔曠紞瀣緞閳哄應鍋撻崒婊勬殢婵☆垪鍓濆姗€濡?
- 闁轰胶澧楀畵浣规償閹惧湱璁ｇ紒澶嬫閸撳ジ寮?`upgrade-v4.4.sql`闁挎稑鐭佽棢闁?`priority`闁靛棔姊梥ort_order` 闁告瑥锕ョ敮鎾存償?闁搞儳鍋為弫鍦博濞嗘垵鍋嶇€殿喗娲忛埀?
- 濡絾鐗犻妴?URL 闁绘鍩栭埀顑跨閹挸顫㈤妷顖滅獥`date`闁靛棔姊梖ilter`闁靛棔姊梩agId` 濞村吋鑹鹃崯鎾诲礂閵夈劎鐔呴柣?query闁挎稑鑻崺娑㈠棘閻楀牆鐏楅柛鎺戞闂娾晠鏌ч悙顒€澶嶉柛姘娴狀喗寰勫鍛Ъ闁告挸绉抽幑銏ゅ礉闄囬～瀣炊娣囨墎鍋?
- 濡絾鐗犻妴澶庣疀椤愶絽绁归梺娆惧櫙缁辩櫗Ctrl+K` 闁艰鲸姘ㄩ崝宥夊箹濠婂懎鍋嶉柕鍡曟Ctrl+Enter` 闁圭粯鍔掑锔界鐠囨彃顫ら柤钘夘槺椤牓濡存稊顤奰 閻犲搫鍟垮ú鏍ㄧ婵犲倶浜柕?
- 闁哄倹婢樼紓鎾寸鐠囨彃顫ら柤钘夘槺椤牓鎳涢鍕楀ǎ鍥ㄧ箓閻°劑宕?`localStorage`闁挎稑鑻崺娑㈠棘閺夋寧鍊甸柛娆樺灡娴狀喗寰勫鍡樼€柡鍫厵閳ь兛鐒﹀Λ鈺呭嫉閻旂补鍋撴担鐣岀闁告柣鍔婇埀顑跨劍瑜颁線鏌嬮幒瀣у亾娴ｉ鍠橀柛蹇撶墢妤犲洭濡存担鍦灱缂佹稒鍎抽幏浼存煣閻愵剙澶嶉柤钘夘槺椤牓濡?
- `/settings` 闁活潿鍔嶉崺娑氭媼閸撗呮瀭濡炪倗顣槐浼村绩椤栨稑鐦ǎ鍥跺枟閺佽偐鈧潧妫涢悥婊堝Υ娴ｅ湱鍙€闁活亜顑呮禍鏇熺┍閿涘嫮鎷ㄩ悗瑙勬皑婵悂骞€娴ｇ鍋撴担铏规嫧閻庤鑹炬禍鏇熺┍閳╁啫鎴块柡?code 闁告粌鐭佽缂備焦鍨垫禍鏇熺┍鎺抽埀?
- 缂佺媴绱曢幃濠囧触鎼粹€抽叡缂侇垵宕电划娲箑閺勫浚娼斿☉鎾抽叄閳ь剚姘ㄩ悡锟犵嵁閹稿孩灏￠柨娑欑閺屽﹥鏅堕悙鐢稿厙缂備胶鍠愮€垫岸寮介崶銊ュ闁告瑱绲介幏浼存閵忕姵鍊婚柟纰樺亾闁哄牆顦幆搴ㄦ偨閵娧勬殢闁规挳顥撳▓?`SYSTEM` 闂侇偅姘ㄩ悡锟犵嵁閹稿孩灏￠柕?

### Changed
- 濡絾鐗犻妴澶嬫交濞戞ê寮抽柡鍐╂构缁鳖參宕楅崼锝庡殺闁告瑦鐗為惌楣冩偨?query 闁告帗绻傞～鎰板礌閺嶎偆鎽ｉ梺顐㈩槺婵悂骞€娓氬﹦绀夊☉鎾崇Т閸熲偓闁搞儱鎼悾楣冩煂瀹ュ洨鏋傚☉鎾虫惈缂嶅寰勯埞搴撳亾?

### Fixed
- `FileController.presign` 濠⒀呭仜婵偞绂掔拠鎻掝潳闁搞儱澧芥晶鏍箥閳ь剟寮垫径瀣秬闁哄稄绻濋悰娆撴晬鐏炶棄娑ч柡鍫濐槸缂嶅宕滃鍥ㄦ殢闁规挳鏀卞﹢顓㈠礆閻樼粯鐝熷ù鐘侯嚙婵喐绋夌€ｎ剛鎷ㄩ悗瑙勪亢缁诲啴鎯冮崟顐ｇ闁?URL 闁归潧绉烽崗姗€鎮介悢绋跨亣濡澘瀚鐑藉触瀹ュ牜鍟忛梻鍌ゅ枛濠€鎾锤閳ь剟濡?
- 濞寸姾顕ф慨鐔煎炊閻愬瓨鏆紒鏃€鐟ㄧ换鍐嫉?闁归潧顑呮慨鈺併€掗崨顖楁晞闁哄啳娉涢幃鎾愁潰閵夛妇顏搁柣鐐叉閻℃瑦绂掔拠鎻掝潳闁靛棔绀佸ù姗€鎮ч崶銉㈠亾娓氣偓閹藉ジ骞掗妷銉﹀闁哄秴娲ㄩ鐑藉礂鐎圭姳绮撻柨娑樼焸娴尖晠宕楀澶嬫瘣闁哄牏鍠庨婵嬪磿閹稿孩娈堕柟璇″枔閳?
- 闁告劗澧楃粚鍗炃庣€ｎ偄搴婄紒鐘愁殔閸ㄥ酣鏌﹂悢鍛婃缂備胶鍠嶇粩瀛樼▔?`AppConstants.MINUTES_PER_ICECREAM`闁挎稑鐬间簺闂傚嫨鍊曢ˇ鎸庣▔?Service 闁告劕鎳橀崳鍛婂緞瀹ュ懐鍩楅梺鎻掔箞閳?

## [4.3.2] 闁?2026-05-20

### Changed
- 濞?iPhone 14闁?90px闁挎稑顦拹鐔兼儎椤旂晫鍨煎ù鍏济€佃尙绮旂拠鎻捫楃紒鏃戝灠缁旈浠﹂埀顒勬晬濮橆剦鍤ら柤鍓蹭簵閳ь兛妞掗幑銏ゅ礉闄囩欢顓㈠礂閵夛絺鍋撴担閿嬪床闁告柡鈧啿骞㈤柣妤€娲㈤埀顑胯兌閺嗘﹢宕滆閳ь兛鑳剁划铏规媼閳ヨ櫕瀚查梺顐ｆ皑閻撯剝銇勯悽鍛婃〃闁革负鍔庨悰搴ｄ沪韫囧海鐟撻柛鎴濈箰閻垰螣椤忓嫭鍊绘繝褋鍨归崵顓熺▔鎼淬垹鐦婚梺绛嬪枟鐎氥垽骞愰妶鍐ｅ亾?
- `AGENTS.md` / `CLAUDE.md` 闁告艾鏈鐐电矓鐠囨彃袟缂佹棏鍨堕埀顒€鍊块崢銈囩棯閿曗偓閻ｉ箖鏁嶇仦鐐潠缁?iPhone 14 濞达絾绮堢拹鐔汇亹閹惧啿顤呴柟闈涱儐濠р偓缂佹棏鍨堕悰娆戞嫚娴ｅ摜鍞ㄩ柛鎴濇閳?

## [4.3.1] 闁?2026-05-19

### Changed
- 闂侇喓鍔庣拋鏌ユ嚇濮橆厽鎷卞☉鎾筹功閸ゅ酣宕滃鍫濇闁告柣鍔岄ˇ顒佺閻ｅ本鏅稿ù婧犲啰姘ㄩ柨娑樿嫰椤︻剚绂掗挊澶堜杭閻犳劑鍎查崹銊╂偨閻斿爼鐛?PostgreSQL 閻庡湱鎳撳▍鎺楀嫉椤忓洨绠ラ悶娑樻湰濡炲倹绋夐鐕佸壘闂侇喓鍔庣拋鏌ュΥ?
- `AGENTS.md` / `CLAUDE.md` 閻炴稏鍎遍崢鏍棯婢跺摜鐟愰柡浣哄瀹撲線骞侀姀鐙€妲诲ù婊冾儐閺呯姷鎷嬮弶璺ㄧЭ闁靛棔绶氶崕瀵哥磾閹绘帩妲靛ù鐘测偓鐕佹綈闁告帗鐟ラ幏浼存偨閻斿爼鐛撻幖瀛樻崌濡插骞庨妶鍫矗婵懓鍊堕埀?

### Fixed
- 濞ｅ浂鍠栭ˇ鏌ユ偩椤忓嫬鈷旈柛鎺擃殙閵嗗啴宕滃鍥朵紓閻犲洩顕цぐ?`/api/animes` 闁告繂绉寸花鑼磼閹惧鈧垶寮懜鍨紦閻熸瑱绲界€?`groups` 閻庝絻澹堥崵褎銇勯悽鍛婃〃缂佸矁娅ｅ▍褔鎯冮崟顖涳紪濡増菧閳?

## [4.3.0] 闁?2026-05-16

### Added
- 闂侇収鍠曞▎銏ゅ嫉瀹ュ懎顫?`MailService` 闁?闁糕晞妗ㄧ花?`spring-boot-starter-mail`闁挎稑鑻ぐ鍌炴焻?HTML 闁哄秶鍘х槐锛勨偓闈涙閻栨粓鏌屽鍥╂瀭闂侇収鍠曞▎銏ゆ晬閸繂鎮戦悗?163/QQ/Gmail SMTP闁?
- `app.mail.enabled` 鐎殿喒鍋撻柛蹇曨劜缁辩櫗false`闁挎稑鐗撶划顖滄媼閵堝繒绀嗗ǎ鍥ㄧ箖鐎垫柨顕ｉ埀顒勫矗閹寸伣浣割嚕韫囨凹鏀藉☉鎾跺皑缁辨紮true` 闁哄啫鐖奸埀顒佷亢缁?SMTP 闁告瑦鍨块埀顑跨窔閸嬫牗绂?
- `.env` / `.env.example` 闁哄倹婢橀·?`MAIL_ENABLED / MAIL_HOST / MAIL_PORT / MAIL_USERNAME / MAIL_PASSWORD / MAIL_FROM / MAIL_FROM_NAME` 闂佹澘绉堕悿鍡樸亜?
- `AdminDto` 闁瑰墎鏅‖?闁?Admin 闁烩晝顭堥崣褏鎷犻柨瀣勾/闁告繂绉寸花?DTO 濞?`AdminController` 闁告劕鎳橀崕瀵哥尵缂佹ê绲归柛妤€娲ｇ拹鐔兼偑椤掑倻褰?DTO 闁哄倸娲ｅ▎?
- `TaskDto.TaskStats` record 闁?濞寸姾顕ф慨鐔虹磼閻旀椿鍚€闁轰胶澧楀畵浣圭?`TaskService` 闁告劕鎳橀崕瀵哥尵閺勫繒璁ｉ柛鎴犲皑缁辨繈宕濋悩鎻掑汲 DTO 濞达絾鎸鹃柈瀛樼瑹婢跺摜鑹?SpringDoc 闁哄棙鎸冲﹢?

### Changed
- `spring-dotenv` 濞撴碍绻嗙粋鍡涙晬閸?.0.0闁? `spring-boot-maven-plugin` 闂佹澘绉堕悿?`workingDirectory` 濞戞挻妞介妴宥夋儎椤旂晫澹岄柣鈺婂枛缂嶅秹鏁嶇€瑰超vn spring-boot:run` 闁哄啰濞€濞撳爼骞嶇€ｎ亜袟 `export` 闁绘粠鍨伴。銊╁矗濮椻偓閸?
- `AuthService.forgotPassword()`闁挎稒姘ㄩ弫鎾寸瑜忛獮鍡樻櫠閸愯法绀刞MAIL_ENABLED=true`闁挎稑顦抽惃鐔兼偨?`MailService` 闁告瑦鍨块埀顑跨窔閸嬫牗绂掔拋鍦闁告繂绉寸花鍙夌▔瀹ュ懎鏅欓弶鈺傛煥濞?`resetUrl`闁挎稒绋戠槐鎴﹀矗閹寸姴绠氬褍鍟╃换姘跺箰娴ｇ鏂ч柡鍫濐槼椤㈡垶绋夐悮瀵哥闂佸墽鍋撶敮鎾礃濞嗘劖锛夐煫?+ 闁告繂绉寸花鍙夋交閺傛寧绀€闁?
- **`TaskService` 闁瑰嘲妫楅崹?* 闁?582 閻炴稑鐬煎▓鎴﹀嫉瀹ュ懎顫ょ紒顐ょ帛鐎垫粓鎳曞畝鍐厬闁瑰嘲妫旂拹?`TaskQueryService`闁挎稑娼st/get/stats/search 缂佹稑顦ぐ褏鎷犵紒妯煎弨閻犲浂婢佺槐? `TaskMutationService`闁挎稑娼弐eate/update/toggle/delete/bulk 缂佹稑顦崯鎾诲箼瀹ュ嫮绋婇柨娑橆檧缁辨繈姊藉鍕У闁告娲橀弸鍐╃鐠轰警妲婚柡澶婂€哥€?
- **Controller 闁衡偓閸︻厽鏆忕€殿喛娅ｇ悮顐﹀垂?DTO** 闁?`FileController.presign` / `AnimeController` / `AuthController` / `NotificationController` 缂佹稑顦扮敮鎾矗閿濆洦鐣?`Map<String, ?>` 闁告繂绉寸花鏌ュ绩闁稖绀嬮柛蹇撳槻閹?DTO/record闁挎稑鑻獮鎾绘⒔?`@Hidden` 闁稿繑绮岀花鎶芥晬鐏炶棄顤呯紒鏃戝灣閺佹捇骞嬮幇顔界暠 SDK 闁烩晛鐡ㄧ敮鎾矗濡ゅ啯鎶?
- 婵炴潙顑堥惁顖炲触鐏炵虎鍔勯梺鎻掔Т閸熸捇鏁嶅顓熺厐濠?`TaskQueryServiceTest`闁?3 闁活潿鍔嬬欢銉╂晬? `TaskMutationServiceTest`闁?2 闁活潿鍔嬬欢銉╂晬婢舵稓绀夐柡鍥х摠閺?`TaskControllerTest` 闁?mock闁挎稒绋戦崣蹇涙煂?135 闁活潿鍔嬬欢銉╂焻濮樺磭绠?

### Fixed
- `FileController.presign` 闁?`Map.of("url", null)` 闁?null 闁稿繈鍎卞顒勫籍?NPE 闁?鐎规瓕灏欓悡锟犳⒔閹邦剙鐓?婵炴垵鐗嗛妵鎴︽晬閸х敡cord 闁告艾鐗婄涵鍫曞箥閼愁垱绁?null闁?

## [4.2.1] 闁?2026-05-15

### Added
- 闁告挸绉撮幃妤冪博椤栨粌顣奸柡鍫墮瑜板潡宕ｉ婵愭綄 闁?Masthead 闁哄嫬澧介妵姘跺礈瀹ュ浂浼?`v4.2.1`闁挎稑顓緊ver 閻忕偞娲滈妵姘跺触鎼达綆浼傞柣妤€鐗婂﹢浼存晬閸喐闄嶉柤?`/api/health.data.version`闁?
- 闁告艾娴烽?`/health` 闁告繂绉寸花鏌ュ棘閺夋鏉?`version` 閻庢稒顨嗛宀勬晬瀹€鈧弫?spring-boot-maven-plugin 闁?`build-info` 闁烩晩鍠楅悥锝夋嚊椤忓嫬袟闁告劖鐟ラ崣?`META-INF/build-info.properties`
- 闁告挸绉堕顒勫几閸曨偆绱﹂柡鍫㈠枛閳ь剚淇虹换?`vite.config.ts` 闁?`define` 婵炲鍔岄崣?`__APP_VERSION__`闁挎稑濂旂粭?`package.json#version` 闁告艾鏈?
- 闁告艾鏈鐐哄礈瀹ュ浂浼?`package.json#version`闁挎稑濂旂粭宀勫触鎼达綆浼?`pom.xml` 濞ｅ洦绻冪€垫梹绋夐埀顒勬嚊?

### Changed
- `deploy.ps1` 闁衡偓绾懐绠婚柨?
  - 闂傚牏鍋樺锔界閹烘拑浣割嚕韫囧海鐟?`Read-Host` 闁煎浜滄慨鈺傤渶濡鍚囬梺顐ｄ亢缁诲啴鏁嶉崼婊呯憹闁告劕绉村畷?NonInteractive 闁硅翰鍎甸弫濠囨晬?
  - tag 鐎瑰憡褰冮悺銊╁捶閵婏附顦ч悹鍝勭枃缁?release commit + retag闁挎稑鐭傛导鈺呭礂瀹ュ娅㈠?
  - CHANGELOG 婵☆偀鍋撻柡灞诲劜閺佸ジ鎯囩€ｎ偅浠橀弶?10 濞?commit + 鐎规悶鍎扮紞鏃堝礌閻氬绀夐悷鏇炴濞?闁?commit 闁告劕绉归崕瀵哥磾?闁汇劌瀚崕蹇氥亹?
- `CLAUDE.md` 闁哄秮鍓濋婊堟晬濮橆兛娣幖鎾敱椤ュ懘寮婚妷锔诲妧缁绢収鍠栭崣鍡涘矗閿濆嫯绀?`http://115.190.233.2:3000/api/health`闁挎稑鐗忕划锟犲礈瀹ュ浂浼?nginx 闁告瑥绉抽崬顒勬晬濞戞ɑ鍊电紒?8080 闁哄牜浜濆В姘舵閹绘帩鍟忓☉鎾剁帛濠р偓闁?

### Fixed
- `SseController` 闁?token 闁哄啰濮甸弲銉╁籍閼稿灚鏆柟?`UnauthorizedException`闁挎稑鐭侀鈧?GlobalExceptionHandler 閺夆晜鏌ㄥú?401闁挎稒绋愮粻锝夊礈瀹ュ棗顫?`IllegalArgumentException` 濞村吋鐭禍?5xx 闁稿繈鍔嶉悥銈夋煥濞嗘帩鍤栨慨鍏夊墲閻撳寮妷銉х

## [4.2.0] 闁?2026-05-15

### Added
- 濞寸姾顕ф慨鐔虹棯瑜嶉悾楣冨籍閼搁潧绲归梺?闁?`Task` 闁哄倹婢橀·?`remindAt` / `remindedAt` / `reminderEnabled` 閻庢稒顨嗛?
- 闁圭粯鍔欓崯瀣嫬閸愩劌顔?闁?`ReminderScheduler` 婵絽绻愰崹搴ㄦ煢閻旂顥囬柟璇茬箰閸╁矂寮甸悢鑸靛床闁告柡妲勭槐婕橰eminderMessage` 闁衡偓椤栨稑鐦?`DAILY` / `TASK` 闁告瑥鏈啯鐎?
- `TaskMapper.selectDueReminderTasks` 闁哄被鍎撮?+ 闂侇喓鍔岄崹搴ｆ閵忕姷绌?`idx_tasks_due_reminders`
- `schema.sql` 閻炴稏鍎遍崣?`user_wechat_bindings` 閻?DDL闁挎稑婢?.1 闂侇剚顨堥弳鈧柨?
- `AGENTS.md` 闁?Codex 闁告绻嬬紞鏃€绋夋繝浣虹憮闁哄倸娲﹂弸鍐浖閿濆繒绀夊☉?`CLAUDE.md` 闁告艾鏈鐐哄矗鐏炶棄鏅哥紒鎾呯畱閻?
- 闁轰胶澧楀畵浣规償閹惧湱璁ｇ紒澶嬫閸撳ジ寮?`upgrade-v4.2.sql`

### Changed
- 濞寸姾顕ф慨鐔煎础閿涘嫬顣?/ 閺夊牊鎸搁崣鍡楊浖?UI 濠㈠爢鍐暯闂佹彃绉甸悗顖炴晬閸у嚲askItem.vue`闁靛棔姊桾askCompose.vue`闁靛棔姊桵asthead.vue`闁靛棔姊桝pp.vue`闁靛棔姊梘lobal.css`闁?
- 闁告挸绉堕顒傜尵鐠囪尙鈧攱绋?SDK 闂佹彃绉甸弻濠囨偨閻旂鐏囬柨娑樻綁openapi.json` + `api/generated/*`闁挎稑顧€缁辨繄鎲伴崱娆愮０ reminder 闁哄倹婢橀悺褍鈻?
- `CLAUDE.md` 濡炪倕鐖奸崕鎾棘閺夋鏉?"闁告绻嬬紞鏃傜棯閿曗偓閻? 婵炲牏顣槐婵堢棯閿旇姤灏?Codex / Claude Code 闁告瑥濂旈弲鍫曞棘閸ャ劊鈧倿宕ョ仦缁㈠妱

### Fixed
- 閻庨潧妫涢悥婊堟煂瀹ュ洨鏋傞梺鍓у亾鐢瓨绋夊鍛櫃缁绢収鍓涚槐顏堟儘?`localhost:5173` 闁?`AuthService` 闁衡偓绾拋鍤?`app.frontend-base-url`闁挎稑娼恊v 濮掓稒顭堥?`localhost:5173`闁挎稑顔塺od 濮掓稒顭堥?`http://115.190.233.2:3000`闁?
- 闂侇偅姘ㄩ悡锛勭尵鐠囪尙鈧攱寰勮閻剟宕樺▎鎾存櫓濞?闁?`NotificationView` 闁衡偓閸︻厽鏆忓鍫嗗啫鏅?key 濞戞挸楠搁幃妤冪博?`TASK_REMINDER` / `TASK_COMPLETED` / `SYSTEM` / `BULK_ACTION` 闁哄鐭俊鍥┾偓闈涚秺缂?

## [4.1.0] 闁?2026-05-11

### Added
- 闁稿浚鍏涚槐顒勫矗?OAuth 闁谎嗩嚙缂?闁?`POST /auth/wechat-mp-login`闁挎稑鐭傞埀顒佷亢缁诲啫顕ラ璁崇箚缂傚啯鍨块妴澶愬箳閸喐缍€ code 闁瑰箍鍨硅ぐ?JWT
- 鐎甸偊鍠曟穱濠傗槈閸喍绱栭柛銉у仩閻?闁?`WechatCallbackController`闁挎稑鏈弫顕€骞愭担瑙勭疀闁告柡鈧櫕鐝ょ紒娑欏劤閹洘顨ュ畝鍐闁靛棔绀侀崣褍鈻旈妸銉︾濠㈣泛绉查埀顑跨閸櫻囨煥椤旇法妲ら柡灞诲劥椤?
- 婵☆垪鍓濆妯衡槈閸喍绱栭柟鎭掑姂閳?闁?`ReminderConsumer` 闁规亽鍎遍崣鍡涘礂椤戣法鑸归柛娆撴敱鑶╅柡澶嬪缁夌兘骞侀銈囩鐎规瓕灏欑划锔锯偓瑙勬皑閺併倝骞嬮柨瀣毆闁告帞澧楅惁锟犲籍閵夈倖宕查柛鏂哄墲瑜颁線鏌?
- 闁活潿鍔嶉崺娑欏緞濮橆剟鎸柛娆愬缁妇鈧?闁?`user_wechat_bindings.app_type` 閻庢稒顨嗛宀勫礌閸濆嫬鐎?`miniprogram` / `mp`
- 闁谎嗩嚙缂嶅秵銇勯棃娑楃俺濞ｅ洠鍓濈€垫粓鏌?闁?`LoginView.vue` 闁哄倹婢橀·鍐磼閼愁垰顥忛柕鍡楄嫰娴滄洘绌遍垾鑼伇闂佹鍠氬▍銉ㄣ亹閺囨ǚ鍋撳鍡楃樆闂?+ OAuth 闁搞儳鍋犻惃鐔稿緞閸曨厽鍊?
- 缂佸顕ф慨鈺冪博椤栨碍褰ラ柟鐟板槻閸欏棝宕?闁?闁归潧顑嗗┃鈧紒鏃戝灠缁ㄦ娊鏌堥妸锔界厐濠⒀呭仦鑶╅柡?闁哄秴娲ㄩ?濠㈣泛娲ｉ崬?闁伙綆浜滄晶?缂備胶鍠曢鎼佸箰婢舵劖灏﹂柡?

### Fixed
- 闁哄啨鍎卞?500 闂佹寧鐟ㄩ?闁?`CalendarView.loadMonth()` 闁哄牆鐗婂﹢顖炲籍閵夛附鍩傞柡鈧崷顓熸殢 `new Date().getDate()` 閻犱緤绱曢悾?
- Swagger UI 闁硅翰鍎甸弫?闁?`main.ts` 婵烇綀顕ф慨?`Object.hasOwn` polyfill闁挎稑鐗嗘禍鏇熺┍閳╁啯锛嬮柣?Chromium 闁稿繒鍘ч鎰版晬?
- Masthead 闁搞儳鍋撻悥锝嗙▔瀹ュ懎璁查悷?闁?Bootstrap Icons 闁哄洦瀵у畷鍙夌▔閸濆嫬鏁堕柤?SVG闁挎稑鐗嗘禍鏇熺┍?WebView 濞戞挸绉存慨鐐存姜閽樺妯嗛梺顔哄妼閻⊙勬媴閹惧瓨鐎ù鐘侯啇缁?
- Masthead 缂佸顕ф慨鈺冪博椤栨稑顒㈤柛?闁?640px 濞寸姰鍎扮粭鍛村绩闁稖绀嬫俊顖ｄ簻閹粌顭ㄥ顒€袟
- TaskItem 濞ｅ洠鍓濇导鍛攦閵忕姴姣?闁?640px 濞寸姰鍎扮粭鍛村棘閸パ呮憻濞戞挸楠搁崢鎾诲极閻楀牆绁﹂柛銊ュ€诲ú鍧楀醇閸℃缍?

### Changed
- 闁圭粯鍔曡ぐ?`loginByWechatOpenid()` 濞戞挸鎼崣锟犳偨閵婏附鐓欐繛澶嬫穿缁辨繄鎮銏㈡瘓缂佸顑呯花顓㈠椽鐏炶棄褰嗗ù鍏碱殔瑜板潡鎯傜拠鑼Э濠㈣泛绉堕弫?
- 闁告娲ㄦ?`user_wechat_bindings` 閻炴稏鍔庣划銊╁几閸曞墎绀刞upgrade-v4.3.sql`闁?

[4.1.0]: https://github.com/user/todo/compare/v4.1.0...HEAD
