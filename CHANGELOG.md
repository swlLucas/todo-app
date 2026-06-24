# Changelog

閺堫剟銆嶉惄顔炬畱閹碘偓閺堝鍣哥憰浣稿綁閺囨潙娼庣拋鏉跨秿閸︺劍顒濋弬鍥︽娑擃厹鈧?

閺嶇厧绱￠柆闈涙儕 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/)閿?
閻楀牊婀伴崣鐑戒紥瀵?[鐠囶厺绠熼崠鏍閺堢悶(https://semver.org/lang/zh-CN/)閿涘湯emVer閿涘鈧?

## [Unreleased]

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
- 娑撳鍤庡顔讳繆閻╃鍙ч崝鐔诲厴娑撳骸绨惧鍐吂閹撮顏崗銉ュ經閿涘苯鍨归梽銈呭彆娴兼褰?鐏忓繒鈻兼惔?H5 缂佹垵鐣鹃妴浣告礀鐠嬪啨鈧浇顓归梼鍛嫲閹绘劙鍟嬮柧鎹愮熅閿涘奔绻氶悾?auth-server 鐠愶箑褰跨€靛棛鐖滄稉濠氭懠鐠侯垬鈧?- 鐞涖儵缍堥悽鐔堕獓閸欘垵鎷峰┃顖氬絺鐢啯涓嶉悶鍡窗`/api/health` 鏉╂柨娲?version/commit/tag/buildTime閿涘苯褰傜敮鍐ㄥ瘶閹煎搫鐢?`RELEASE.txt`閿涘矂鍎寸純鏌ョ帛鐠併倖瀚嗙紒婵婂壈閺嶆垵鎷伴張?tag 娴溠呭⒖閵?- 閸氬牆鑻熺€瑰鍙忛崝鐘叉祼娑撳海娅ヨぐ鏇€夐弻鏂垮閺€鐟板З閿涘瞼鏁撴禍褔鍎寸純鑼埠娑撯偓閸╄桨绨鍙夊絹娴溿們鈧礁鍑￠幍?tag 閻?`v5.2.0` 娴溠呭⒖閵?
## [5.0.0] - 2026-06-14

### Security
- 閺傚洣娆㈡稉濠佺炊閹稿鐡熼弫甯礄magic bytes閿涘鐗庢宀€婀＄€圭偛娴橀悧鍥╄閸ㄥ绱濋拃鐣屾磸閹碘晛鐫嶉崥宥囨暠妤犲矁鐦夐崥搴ｆ畱 MIME 閸欏秵甯归敍灞肩瑝閸愬秳淇婃禒璇差吂閹撮顏?`Content-Type` 閸滃苯甯慨瀣瀮娴犺泛鎮曢敍灞炬建缂佹繀鍚夌憗鍛瀮娴犺泛顕遍懛瀵告畱鐎涙ê鍋嶉崹?XSS閵?
- 娑撳﹣绱舵径杈Е闁挎瑨顕ゆ穱鈩冧紖閼磋鲸鏅遍敍灞肩閻楁稑鎼锋惔鏂剧秼/閸棙鐖ゆ禒鍛弳閺冦儱绻旈敍灞筋嚠婢舵牞绻戦崶鐐衡偓姘辨暏閺傚洦顢嶉妴?
- 闂勬劖绁﹂幍鈺佺潔閸掗绗傛导鐙呯礄30/min閿涘鈧垢resign閿?20/min閿涘鈧讣SE ticket閿?0/min閿涘鈧?
- 瀵邦喕淇婇崶鐐剁殶婢х偛濮為弮鍫曟？閹磋櫕鏌婃ご婊冨閺嶏繝鐛欓敍鍩?00s閿涘绗?nonce 閸樺鍣搁敍宀勬Щ濮濄垹娲栫拫鍐櫢閺€淇扁偓?
- presign 瑜版帒鐫橀弽锟犵崣閺€閫涜礋閹?`objectKey` 缁墽鈥橀崠褰掑帳閿涘本绉烽梽?URL 缂傛牜鐖滃顔肩磽鐠囶垰鍨介妴?
- JWKS 鐟欐帟澹婇弰鐘茬殸閸旂姷娅ч崥宥呭礋閿涘澆ser/admin/guest閿涘绱濇潻鍥ㄦ姢閼?role 闂冭尪绉洪弶鍐︹偓?

### Changed
- 閸忋劎鐝崚鍥ㄥ床 HTTPS閿涙艾澧犵粩?Nginx 缂佸牊顒?TLS閿?43 + HTTP/2 + HSTS閿涘绱?0 缁旑垰褰涙禒鍛粵 ACME 妤犲矁鐦夋稉?301 鐠哄疇娴嗛敍姹RS閵嗕梗auth.issuer-uri`閵嗕梗frontend-base-url` 姒涙顓婚崐鍏兼暭娑?`https://todo.5vvvl.top`閿涙稑鎮楃粩顖氭儙閻?`forward-headers-strategy`閵嗗倽绺肩粔缁橆劄妤犮倛顫?`HTTPS_MIGRATION.md`閵?

## [4.4.6] - 2026-06-05

### Fixed
- 閸ュ墽澧栨稉宥嗘▔缁€鐑樼壌閸ョ姳鎱ㄦ径宥忕窗`application-prod.yml` CORS 閻ц棄鎮曢崡鏇炲閸?`https://5vvvl.top,https://*.5vvvl.top`閵嗗倹顒濋崜宥夆偓姘崇箖閺傛澘鐓欓崥?`todo.5vvvl.top` 鐠佸潡妫堕弮璁圭礉濞村繗顫嶉崳銊ユ倱濠?POST `/files/presign` 閹煎搫鐢?Origin header閿涘矁顫?Spring Security 娴?`403 Invalid CORS request` 閹锋帞绮烽敍鍧坲rl 娑撳秴鐢?Origin 閺佸懏妫ゅ▔鏇烆槻閻滃府绱氶敍灞筋嚤閼?OssImage 閸ョ偤鈧偓閸掓澘銇戦弫鍫㈡畱閺冄傜閻楁稑鐓欓崥宥冣偓浣告禈閻楀洩顥囧鈧妴?

### Changed
- `OssImage` presign 婢惰精瑙﹂崥搴㈠瘻 1s/3s/6s 闁偓闁潡鍣哥拠鏇礄閸?3 濞嗏槄绱氶敍宀€缍夌紒婊勫閸斻劍鍨ㄩ崥搴ｎ伂閻厽娈忛柌宥呮儙娑撳秴鍟€鐎佃壈鍤у闀愮畽鐟佸倸娴橀敍灞藉讲閼奉亝鍓ら弮鐘绘付閸掗攱鏌婇妴?

## [4.4.5] - 2026-06-05

### Fixed
- SSE 鐎圭偞妞傞幒銊┾偓浣锋叏婢跺稄绱癭SseController` 閺€閫涜礋娴兼ê鍘涢悽?`JwtDecoder` 妤犲矁鐦?RS256 token閿涘潊uth-server 閻劍鍩涢敍澶涚礉闂勫秶楠囨穱婵堟殌 HS256 鐠侯垰绶為敍鍫濅簳娣囷紕娅ヨぐ鏇炲悑鐎圭櫢绱氶敍娑楁叏婢跺秴澧犻幍鈧張?auth-server 閻劍鍩?SSE 鏉╃偞甯撮幐浣虹敾 401閿涘苯鐤勯弮鑸垫纯閺傛澘鐣崗銊ャ亼閺佸牄鈧?

## [4.4.4] - 2026-06-05

### Fixed
- 缁夊娅?nginx `pv` cookie 闂傛悂妫敍瀹峵odo.5vvvl.top` 鐎佃澧嶉張澶庮問鐎广垻娲块幒銉ュ讲鐠佸潡妫堕敍灞肩瑝閸愬秹鍣哥€规艾鎮滈崚?`5vvvl.top`閵?

## [4.4.3] - 2026-06-05

### Fixed
- 娣囶喖顦茬€涙﹢鍣洪崶鍓у URL 娴ｈ法鏁ゆ潻鍥ㄦ埂娑撳啰澧板ù瀣槸閸╃喎鎮曢敍鍧刪d-bkt.clouddn.com`閿涘顕遍懛?`ERR_CONNECTION_CLOSED` 閻ㄥ嫰妫舵０姗堢窗`generatePresignedUrl` 娴犲骸鐡ㄩ柌?URL 娑擃厽褰侀崣?key閿涘瞼鏁よぐ鎾冲闁板秶鐤嗛崺鐔锋倳闁插秴缂撻崥搴ょ箲閸ョ偟顒烽崥宥夋懠閹恒儻绱濋崗鐓庮啇娴犵粯鍓伴弮褍鐓欓崥宥冣偓?
- `application-prod.yml` 娑?`base-url` 鐎涙顔岄弴瀛橆劀娑?`domain`閿涘矁藟閸?`presign-expire-seconds`閿?600s閿涘鈧?
- `OssConfig` 閺傛澘顤?`presignExpireSeconds` 鐎涙顔岄妴?

## [4.4.2] - 2026-06-05

### Changed
- 閺傚洣娆㈢€涙ê鍋嶆禒?AWS S3 SDK 閸掑洦宕查崚棰佺閻楁稐绨崢鐔烘晸 SDK閿涘潿iniu-java-sdk 7.19.0閿涘鈧?
- OSS 闁板秶鐤嗙€涙顔岀紒鐔剁娑?`app.oss.{access-key,secret-key,bucket,domain,prefix}`閿涘矂鈧俺绻冮悳顖氼暔閸欐﹢鍣?`OSS_ACCESS_KEY`閵嗕梗OSS_SECRET_KEY`閵嗕梗QINIU_BUCKET`閵嗕梗QINIU_DOMAIN`閵嗕梗QINIU_PREFIX` 濞夈劌鍙嗛妴?
- bucket 閸忣剙绱戠拠浼欑礉閺傚洣娆㈢拋鍧楁６閺€閫涜礋閻╁瓨甯存潻鏂挎礀 CDN 閸忣剙绱?URL閿涘潉https://img.5vvvl.top/閳ヮ泦閿涘绱濈粔濠氭珟妫板嫮顒烽崥宥夆偓鏄忕帆閵?

### Fixed
- nginx pv 闂傛悂妫柌宥呯暰閸氭垵婀撮崸鈧禒?`http://115.190.233.2/` 閺囧瓨顒滄稉?`https://5vvvl.top/`閵?

## [4.4.1] - 2026-05-28

### Fixed
- Route uploaded OSS images through backend `/files/presign` before rendering, so task attachments, user avatars, and anime covers no longer depend on the temporary Qiniu test domain being browser-accessible.
- Extend `/files/presign` ownership checks to allow the current user's task images, avatar image, and non-deleted anime cover images.

## [4.4.0] 閳?2026-05-26

### Added
- 鏉╂劕濮╃猾璇茬€烽崚鍡欒閿涙碍鏌婃晶?`sport_type` 鐎涙顔岄崪?`upgrade-v4.5.sql`閿涘奔鎹㈤崝掳鈧焦膩閺夎￥鈧礁顦查崚韬测偓浣割嚤閸忋儱顕遍崙鍝勬嫲 CSV 鐎电厧鍤崸鍥︾箽閻ｆ瑨绻嶉崝銊ュ瀻缁紮绱濈紒鐔活吀妞ゅ灚鏌婃晶鐐剁箥閸斻劎琚崹瀣瀻鐢啨鈧?
- 閺冦儱宸荤憴鍡楁禈楠炲瓨婀€韫囶偊鈧喕鐑︽潪顒婄窗`CalendarView.vue` 妞ゅ爼鍎撮弬鏉款杻楠炵繝鍞?閺堝牓鈧瀚ㄩ崳顭掔礉閸欘垳娲块幒銉ㄧ儲鏉烆剙鍩岄幐鍥х暰閺堝牅鍞ら妴?
- 娴犺濮熼弨顖涘瘮 `priority` 娴兼ê鍘涚痪褍鎷?`sort_order` 閹靛濮╅幒鎺戠碍閿涙盯顩绘い鍏告崲閸斺€冲幢閺勫墽銇氭导妯哄帥缁狙冭嫙閺€顖涘瘮閸氬本妫╅張鐔峰敶閹锋牗瀚块幒鎺戠碍閵?
- 娴犺濮熼崶鐐存暪缁旀瑱绱伴崚鐘绘珟鏉╂稑鍙嗛崶鐐存暪缁旀瑱绱濋崣顖涗划婢跺稄绱遍弨顖涘瘮閹靛濮╁〒鍛敄閿涘苯鑻熼悽杈殶鎼达箑娅掑〒鍛倞 30 婢垛晛澧犻崚鐘绘珟閻ㄥ嫪鎹㈤崝鈥冲挤閸忓疇浠堥弫鐗堝祦閵?
- 濡剝婢樺В蹇旀）閼奉亜濮╅悽鐔稿灇鐠嬪啫瀹抽敍姘槨婢?00:05 娑撶儤澧嶉張澶婃儙閻劎鏁ら幋椋庢晸閹存劕缍嬫径鈺呪偓鍌滄暏濡剝婢橀妴?
- 閺佺増宓佹惔鎾圭讣缁夋槒鍓奸張?`upgrade-v4.4.sql`閿涘矁藟閸?`priority`閵嗕梗sort_order` 閸欏﹥甯撴惔?閸ョ偞鏁圭粩娆戝偍瀵洏鈧?
- 妫ｆ牠銆?URL 閻樿埖鈧礁鎮撳銉窗`date`閵嗕梗filter`閵嗕梗tagId` 娴兼艾鍟撻崗銉ㄧ熅閻?query閿涘苯鍩涢弬鐗堝灗閸掑棔闊╅柧鐐复閸氬孩浠径宥呯秼閸撳秳鎹㈤崝陇顫嬮崶淇扁偓?
- 妫ｆ牠銆夎箛顐ｅ祹闁款噯绱癭Ctrl+K` 閼辨氨鍔嶉幖婊呭偍閵嗕梗Ctrl+Enter` 閹绘劒姘︽禒璇插閼藉顭堥妴涔` 鐠哄啿娲栨禒濠傘亯閵?
- 閺傛澘缂撴禒璇插閼藉顭堥懛顏勫З娣囨繂鐡ㄩ崚?`localStorage`閿涘苯鍩涢弬鏉挎倵閸欘垱浠径宥嗘瀮閺堫兙鈧焦妫╅張鐔粹偓浣界箥閸斻劊鈧焦褰侀柋鎺嬧偓浣风喘閸忓牏楠囬妴浣圭垼缁涙儳鎷伴柧鐐复閼藉顭堥妴?
- `/settings` 閻劍鍩涚拋鍓х枂妞ょ绱伴弨顖涘瘮娣囶喗鏁肩€靛棛鐖滈妴浣圭叀閻浜曟穱锛勭拨鐎规氨濮搁幀浣碘偓浣虹拨鐎规艾浜曟穱鈩冨房閺?code 閸滃矁袙缂佹垵浜曟穱掳鈧?
- 缁狅紕鎮婇崥搴″酱缁崵绮洪幀鏄忣潔娑撳酣鈧氨鐓￠獮鎸庢尡閿涙碍鏌婃晶鐐甸兇缂佺喐瀵氶弽鍥ㄥ复閸欙絽鎷伴棃銏犳倻閹碘偓閺堝鎯庨悽銊ф暏閹撮娈?`SYSTEM` 闁氨鐓￠獮鎸庢尡閵?

### Changed
- 妫ｆ牠銆夋潻娑樺弳閺冩湹绱崗鍫ｎ嚢閸欐牞鐭鹃悽?query 閸掓繂顫愰崠鏍摣闁濮搁幀渚婄礉娑撳秴鍟€閸ュ搫鐣鹃柌宥囩枂娑撳搫缍嬫径鈹库偓?

### Fixed
- `FileController.presign` 婢х偛濮炴禒璇插閸ュ墽澧栭幍鈧張澶嬫綀閺嶏繝鐛欓敍灞藉涧閺堝缍嬮崜宥囨暏閹撮攱婀崚鐘绘珟娴犺濮熸稉瀣拨鐎规俺绻冮惃鍕禈閻?URL 閹靛秷鍏橀悽鐔稿灇妫板嫮顒烽崥宥堫問闂傤喖婀撮崸鈧妴?
- 娴犺濮熼崶鐐存暪缁旀瑨绻冮張?閹靛濮╁〒鍛敄閺冭泛鎮撳銉︾閻炲棗鐡欐禒璇插閵嗕礁娴橀悧鍥モ偓渚€鎽奸幒銉ユ嫲閺嶅洨顒烽崗瀹犱粓閿涘矂浼╅崗宥夋毐閺堢喎顒濋崕鎸庢殶閹诡喓鈧?
- 閸愮増绌卞ǎ瀣床缁犳鍨庨柦鐔告殶缂佺喍绔存稉?`AppConstants.MINUTES_PER_ICECREAM`閿涘瞼些闂勩倕顦挎稉?Service 閸愬懘鍣告径宥呯埗闁插繈鈧?

## [4.3.2] 閳?2026-05-20

### Changed
- 娴?iPhone 14閿?90px閿涘璐熼惄顔界垼娴兼ê瀵茬粔璇插З缁旑垰绔风仦鈧敍姘嚤閼割亗鈧椒鎹㈤崝陇绶崗銉ｂ偓浣锋崲閸斺€冲幢閻楀洢鈧胶鏆橀崜褋鈧胶绮虹拋鈥虫嫲闁氨鐓℃い鐢告桨閸︺劎鐛庣仦蹇庣瑓閸戝繐鐨Ο顏勬倻濠с垹鍤稉搴㈠瘻闁筋喗瀚㈤幐銈冣偓?
- `AGENTS.md` / `CLAUDE.md` 閸氬本顒炵粔璇插З缁旑垶鈧倿鍘ょ痪锕€鐣鹃敍灞炬绾?iPhone 14 娴ｆ粈璐熻ぐ鎾冲閹靛婧€缁旑垶鐛欑拠浣哥唨閸戝棎鈧?

## [4.3.1] 閳?2026-05-19

### Changed
- 闁劎璁查懘姘拱娑撳﹦鍤庨崜宥堝殰閸斻劌顦禒鐣屾晸娴溠冪氨閿涘苯顦禒钘夈亼鐠愩儲鍨ㄩ悽鐔堕獓 PostgreSQL 鐎圭懓娅掗張顏囩箥鐞涘本妞傛稉顓燁剾闁劎璁查妴?
- `AGENTS.md` / `CLAUDE.md` 鐞涖儱鍘栫痪澶哥瑐閺佺増宓侀幁銏狀槻娴滃鏅犵拋鏉跨秿閵嗕線鍎寸純鎻掝槵娴犲€燁潐閸掓瑥鎷伴悽鐔堕獓鎼存捇妲婚幎銈堫洣濮瑰倶鈧?

### Fixed
- 娣囶喖顦查悾顏勫⒔閸掓銆冮崜宥囶伂鐠囪褰?`/api/animes` 閸濆秴绨茬紒鎾寸€弮鑸垫弓鐟欙絽瀵?`groups` 鐎佃壈鍤фい鐢告桨缁岃櫣娅ч惃鍕６妫版ǜ鈧?

## [4.3.0] 閳?2026-05-16

### Added
- 闁喕娆㈤張宥呭 `MailService` 閳?閸╄桨绨?`spring-boot-starter-mail`閿涘苯褰傞柅?HTML 閺嶇厧绱＄€靛棛鐖滈柌宥囩枂闁喕娆㈤敍鍫濆悑鐎?163/QQ/Gmail SMTP閿?
- `app.mail.enabled` 瀵偓閸忕绱癭false`閿涘牓绮拋銈忕礆娣囨繃瀵斿鈧崣鎴災佸蹇氼攽娑撶尨绱漙true` 閺冨爼鈧俺绻?SMTP 閸欐垿鈧線鍋栨禒?
- `.env` / `.env.example` 閺傛澘顤?`MAIL_ENABLED / MAIL_HOST / MAIL_PORT / MAIL_USERNAME / MAIL_PASSWORD / MAIL_FROM / MAIL_FROM_NAME` 闁板秶鐤嗘い?
- `AdminDto` 閹剁晫顬?閳?Admin 閻╃鍙х拠閿嬬湴/閸濆秴绨?DTO 娴?`AdminController` 閸愬懘鍎寸猾缁樺絹閸楀洣璐熼悪顒傜彌 DTO 閺傚洣娆?
- `TaskDto.TaskStats` record 閳?娴犺濮熺紒鐔活吀閺佺増宓佹禒?`TaskService` 閸愬懘鍎寸猾鏄忕讣閸戠尨绱濋崝鐘插弳 DTO 娴ｆ挾閮存笟澶哥艾 SpringDoc 閺嗘挳婀?

### Changed
- `spring-dotenv` 娓氭繆绂嗛敍鍧?.0.0閿? `spring-boot-maven-plugin` 闁板秶鐤?`workingDirectory` 娑撴椽銆嶉惄顔界壌閻╊喖缍嶉敍瀹峬vn spring-boot:run` 閺冪娀娓堕幍瀣З `export` 閻滎垰顣ㄩ崣姗€鍣?
- `AuthService.forgotPassword()`閿涙氨鏁撴禍褏骞嗘晶鍐跨礄`MAIL_ENABLED=true`閿涘鐨熼悽?`MailService` 閸欐垿鈧線鍋栨禒璁圭礉閸濆秴绨叉稉宥呭晙鏉╂柨娲?`resetUrl`閿涙稑绱戦崣鎴犲箚婢у啩绻氶幐浣稿斧閺堝顢戞稉鐚寸礄闁剧偓甯撮崘娆愭）韫?+ 閸濆秴绨叉潻鏂挎礀閿?
- **`TaskService` 閹峰棗鍨?* 閳?582 鐞涘瞼娈戦張宥呭缁粯瀵滈懕宀冪煑閹峰棔璐?`TaskQueryService`閿涘潤ist/get/stats/search 缁涘褰х拠缁樼叀鐠囶澁绱? `TaskMutationService`閿涘潏reate/update/toggle/delete/bulk 缁涘鍟撻幙宥勭稊閿涘绱濋梽宥勭秵閸楁洘鏋冩禒璺侯槻閺夊倸瀹?
- **Controller 閺€鍦暏瀵櫣琚崹?DTO** 閳?`FileController.presign` / `AnimeController` / `AuthController` / `NotificationController` 缁涘甯撮崣锝囨畱 `Map<String, ?>` 閸濆秴绨查弨閫涜礋閸忓嘲鎮?DTO/record閿涘苯骞撻梽?`@Hidden` 閸忔粌绨抽敍灞藉缁旑垳鏁撻幋鎰畱 SDK 閻╁瓨甯撮崣妤冩抄
- 濞村鐦崥灞绢劄闁插秴鍟撻敍姘煀婢?`TaskQueryServiceTest`閿?3 閻劋绶ラ敍? `TaskMutationServiceTest`閿?2 閻劋绶ラ敍澶涚礉閺囧瓨鏌?`TaskControllerTest` 閸?mock閿涙稑鍙忛柌?135 閻劋绶ラ柅姘崇箖

### Fixed
- `FileController.presign` 閺?`Map.of("url", null)` 閸?null 閸忋儱寮弮?NPE 閻?瀹歌尙鐓￠梽鎰煑"濞戝牆銇戦敍鍧甧cord 閸氬牊纭堕幍鑳祰 null閿?

## [4.2.1] 閳?2026-05-15

### Added
- 閸撳秴鎮楃粩顖滃閺堫剙褰块崣顖濐潌 閳?Masthead 閺勫墽銇氶崜宥囶伂 `v4.2.1`閿涘over 鐏炴洜銇氶崥搴ｎ伂閻楀牊婀伴敍鍫熸降閼?`/api/health.data.version`閿?
- 閸氬海顏?`/health` 閸濆秴绨查弬鏉款杻 `version` 鐎涙顔岄敍宀€鏁?spring-boot-maven-plugin 閻?`build-info` 閻╊喗鐖ｉ懛顏勫З閸愭瑥鍙?`META-INF/build-info.properties`
- 閸撳秶顏弸鍕紦閺堢喖鈧俺绻?`vite.config.ts` 閻?`define` 濞夈劌鍙?`__APP_VERSION__`閿涘奔绗?`package.json#version` 閸氬本顒?
- 閸氬本顒為崜宥囶伂 `package.json#version`閿涘奔绗岄崥搴ｎ伂 `pom.xml` 娣囨繃瀵旀稉鈧懛?

### Changed
- `deploy.ps1` 閺€纭呯箻閿?
  - 闂堢偘姘︽禍鎺撃佸蹇庣瑓 `Read-Host` 閼奉亜濮╂妯款吇闁俺绻冮敍鍫滅瑝閸愬秴宕?NonInteractive 閹躲儵鏁婇敍?
  - tag 瀹告彃鐡ㄩ崷銊︽鐠哄疇绻?release commit + retag閿涘矂浼╅崗宥夊櫢婢?
  - CHANGELOG 濡偓閺屻儲鏁奸惇瀣付鏉?10 娑?commit + 瀹搞儰缍旈崠鐚寸礉鐟曞棛娲?閸?commit 閸愬秹鍎寸純?閻ㄥ嫭鍎忚ぐ?
- `CLAUDE.md` 閺嶁剝顒滈敍姘淮鎼撮攱顥呴弻銉︻劀绾喖鍙嗛崣锝勮礋 `http://115.190.233.2:3000/api/health`閿涘牏绮￠崜宥囶伂 nginx 閸欏秳鍞敍娑樻倵缁?8080 閺堫亝姣氶棁鎻掝問娑撶粯婧€閿?

### Fixed
- `SseController` 閸?token 閺冪姵鏅ラ弮鑸垫暭閹?`UnauthorizedException`閿涘矁顔€ GlobalExceptionHandler 鏉╂柨娲?401閿涙稐绠ｉ崜宥嗗 `IllegalArgumentException` 娴兼矮浜?5xx 閸忋劍鐖ら柨娆掝嚖濮光剝鐓嬮弮銉ョ箶

## [4.2.0] 閳?2026-05-15

### Added
- 娴犺濮熺痪褍鐣鹃弮鑸靛絹闁?閳?`Task` 閺傛澘顤?`remindAt` / `remindedAt` / `reminderEnabled` 鐎涙顔?
- 閹绘劙鍟嬬拫鍐ㄥ 閳?`ReminderScheduler` 濮ｅ繐鍨庨柦鐔稿閹诲繐鍩岄張鐔舵崲閸斺槄绱漙ReminderMessage` 閺€顖涘瘮 `DAILY` / `TASK` 閸欏本膩瀵?
- `TaskMapper.selectDueReminderTasks` 閺屻儴顕?+ 闁劌鍨庣槐銏犵穿 `idx_tasks_due_reminders`
- `schema.sql` 鐞涖儱鍙?`user_wechat_bindings` 鐞?DDL閿涘澊4.1 闁鏆€閿?
- `AGENTS.md` 閳?Codex 閸楀繋缍旀稉濠佺瑓閺傚洦鏋冨锝忕礉娑?`CLAUDE.md` 閸氬本顒為崣灞藉晸缁撅箑鐣?
- 閺佺増宓佹惔鎾圭讣缁夋槒鍓奸張?`upgrade-v4.2.sql`

### Changed
- 娴犺濮熼崡锛勫 / 鏉堟挸鍙嗗?UI 婢堆冪畽闁插秵鐎敍鍧凾askItem.vue`閵嗕梗TaskCompose.vue`閵嗕梗Masthead.vue`閵嗕梗App.vue`閵嗕梗global.css`閿?
- 閸撳秶顏猾璇茬€锋稉?SDK 闁插秵鏌婇悽鐔稿灇閿涘潉openapi.json` + `api/generated/*`閿涘绱濈憰鍡欐磰 reminder 閺傛澘鐡у▓?
- `CLAUDE.md` 妞ゅ爼鍎撮弬鏉款杻 "閸楀繋缍旂痪锕€鐣? 濞堢绱濈痪锔芥将 Codex / Claude Code 閸欏奔鏅堕弬鍥ㄣ€傞崥灞绢劄

### Fixed
- 鐎靛棛鐖滈柌宥囩枂闁剧偓甯存稉宥呭晙绾剛绱惍?`localhost:5173` 閳?`AuthService` 閺€纭咁嚢 `app.frontend-base-url`閿涘潐ev 姒涙顓?`localhost:5173`閿涘rod 姒涙顓?`http://115.190.233.2:3000`閿?
- 闁氨鐓＄猾璇茬€锋径褍鐨崘娆撴晩娴?閳?`NotificationView` 閺€鍦暏婢堆冨晸 key 娑撳骸鎮楃粩?`TASK_REMINDER` / `TASK_COMPLETED` / `SYSTEM` / `BULK_ACTION` 閺嬫矮濡囩€靛綊缍?

## [4.1.0] 閳?2026-05-11

### Added
- 閸忣兛绱崣?OAuth 閻ц缍?閳?`POST /auth/wechat-mp-login`閿涘矂鈧俺绻冨顔讳繆缂冩垿銆夐幒鍫熸綀 code 閹广垹褰?JWT
- 瀵邦喕淇婂☉鍫熶紖閸ョ偠鐨?閳?`WechatCallbackController`閿涘本鏁幐浣规箛閸斺€虫珤缁涙儳鎮曟宀冪槈閵嗕礁鍙у▔銊ユ礀婢跺秲鈧礁鍙ч柨顔跨槤閺屻儴顕?
- 濡剝婢樺☉鍫熶紖閹恒劑鈧?閳?`ReminderConsumer` 閹恒儱鍙嗛崗顑跨船閸欓攱膩閺夋寧绉烽幁顖ょ礉瀹歌尙绮︾€规氨鏁ら幋閿嬫暪閸掔増鐦￠弮銉ゆ崲閸斺剝褰侀柋?
- 閻劍鍩涙径姘挬閸欐壆绮︾€?閳?`user_wechat_bindings.app_type` 鐎涙顔岄崠鍝勫瀻 `miniprogram` / `mp`
- 閻ц缍嶆い闈涗簳娣団剝瀵滈柦?閳?`LoginView.vue` 閺傛澘顤冪紒鑳閵嗗苯浜曟穱鈥茬闁款喚娅ヨぐ鏇樷偓宥嗗瘻闁?+ OAuth 閸ョ偠鐨熸径鍕倞
- 缁夎濮╃粩顖氭彥閹瑰嘲鍙嗛崣?閳?閹靛婧€缁旑垰绨抽柈銊︽煀婢х偞膩閺?閺嶅洨顒?婢跺洣鍞?閻ｎ亜澧?缂佺喕顓搁幐澶愭尦閺?

### Fixed
- 閺冦儱宸?500 闁挎瑨顕?閳?`CalendarView.loadMonth()` 閺堝牊婀弮銉︽埂閺€鍦暏 `new Date().getDate()` 鐠侊紕鐣?
- Swagger UI 閹躲儵鏁?閳?`main.ts` 濞ｈ濮?`Object.hasOwn` polyfill閿涘牆浜曟穱鈩冩＋閻?Chromium 閸忕厧顔愰敍?
- Masthead 閸ョ偓鐖ｆ稉宥呭讲鐟?閳?Bootstrap Icons 閺囨寧宕叉稉鍝勫敶閼?SVG閿涘牆浜曟穱?WebView 娑撳秴濮炴潪钘夘樆闁劌鐡ф担鎾存瀮娴犺绱?
- Masthead 缁夎濮╃粩顖涘閸?閳?640px 娴犮儰绗呴弨閫涜礋濡亜鎮滃姘З
- TaskItem 娣団剝浼呭┃銏犲毉 閳?640px 娴犮儰绗呴弬鍥х摟娑撳骸鍘撻弫鐗堝祦閸ㄥ倻娲块崼鍡楀綌

### Changed
- 閹绘劕褰?`loginByWechatOpenid()` 娑撳搫鍙￠悽銊︽煙濞夋洩绱濈悮顐㈢毈缁嬪绨崪灞藉彆娴兼褰块惂璇茬秿婢跺秶鏁?
- 閸楀洨楠?`user_wechat_bindings` 鐞涖劎绮ㄩ弸鍕剁礄`upgrade-v4.3.sql`閿?

[4.1.0]: https://github.com/user/todo/compare/v4.1.0...HEAD
