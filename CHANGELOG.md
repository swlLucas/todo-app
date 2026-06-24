# Changelog

鏈」鐩殑鎵€鏈夐噸瑕佸彉鏇村潎璁板綍鍦ㄦ鏂囦欢涓€?

鏍煎紡閬靛惊 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/)锛?
鐗堟湰鍙烽伒寰?[璇箟鍖栫増鏈琞(https://semver.org/lang/zh-CN/)锛圫emVer锛夈€?

## [Unreleased]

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
- 涓嬬嚎寰俊鐩稿叧鍔熻兘涓庡簾寮冨鎴风鍏ュ彛锛屽垹闄ゅ叕浼楀彿/灏忕▼搴?H5 缁戝畾銆佸洖璋冦€佽闃呭拰鎻愰啋閾捐矾锛屼繚鐣?auth-server 璐﹀彿瀵嗙爜涓婚摼璺€?- 琛ラ綈鐢熶骇鍙拷婧彂甯冩不鐞嗭細`/api/health` 杩斿洖 version/commit/tag/buildTime锛屽彂甯冨寘鎼哄甫 `RELEASE.txt`锛岄儴缃查粯璁ゆ嫆缁濊剰鏍戝拰鏈?tag 浜х墿銆?- 鍚堝苟瀹夊叏鍔犲浐涓庣櫥褰曢〉鏌斿寲鏀瑰姩锛岀敓浜ч儴缃茬粺涓€鍩轰簬宸叉彁浜ゃ€佸凡鎵?tag 鐨?`v5.2.0` 浜х墿銆?
## [5.0.0] - 2026-06-14

### Security
- 鏂囦欢涓婁紶鎸夐瓟鏁帮紙magic bytes锛夋牎楠岀湡瀹炲浘鐗囩被鍨嬶紝钀界洏鎵╁睍鍚嶇敱楠岃瘉鍚庣殑 MIME 鍙嶆帹锛屼笉鍐嶄俊浠诲鎴风 `Content-Type` 鍜屽師濮嬫枃浠跺悕锛屾潨缁濅吉瑁呮枃浠跺鑷寸殑瀛樺偍鍨?XSS銆?
- 涓婁紶澶辫触閿欒淇℃伅鑴辨晱锛屼竷鐗涘搷搴斾綋/鍫嗘爤浠呭叆鏃ュ織锛屽澶栬繑鍥為€氱敤鏂囨銆?
- 闄愭祦鎵╁睍鍒颁笂浼狅紙30/min锛夈€乸resign锛?20/min锛夈€丼SE ticket锛?0/min锛夈€?
- 寰俊鍥炶皟澧炲姞鏃堕棿鎴虫柊椴滃害鏍￠獙锛埪?00s锛変笌 nonce 鍘婚噸锛岄槻姝㈠洖璋冮噸鏀俱€?
- presign 褰掑睘鏍￠獙鏀逛负鎸?`objectKey` 绮剧‘鍖归厤锛屾秷闄?URL 缂栫爜宸紓璇垽銆?
- JWKS 瑙掕壊鏄犲皠鍔犵櫧鍚嶅崟锛坲ser/admin/guest锛夛紝杩囨护鑴?role 闃茶秺鏉冦€?

### Changed
- 鍏ㄧ珯鍒囨崲 HTTPS锛氬墠绔?Nginx 缁堟 TLS锛?43 + HTTP/2 + HSTS锛夛紝80 绔彛浠呭仛 ACME 楠岃瘉涓?301 璺宠浆锛汣ORS銆乣auth.issuer-uri`銆乣frontend-base-url` 榛樿鍊兼敼涓?`https://todo.5vvvl.top`锛涘悗绔惎鐢?`forward-headers-strategy`銆傝縼绉绘楠よ `HTTPS_MIGRATION.md`銆?

## [4.4.6] - 2026-06-05

### Fixed
- 鍥剧墖涓嶆樉绀烘牴鍥犱慨澶嶏細`application-prod.yml` CORS 鐧藉悕鍗曞姞鍏?`https://5vvvl.top,https://*.5vvvl.top`銆傛鍓嶉€氳繃鏂板煙鍚?`todo.5vvvl.top` 璁块棶鏃讹紝娴忚鍣ㄥ悓婧?POST `/files/presign` 鎼哄甫 Origin header锛岃 Spring Security 浠?`403 Invalid CORS request` 鎷掔粷锛坈url 涓嶅甫 Origin 鏁呮棤娉曞鐜帮級锛屽鑷?OssImage 鍥為€€鍒板け鏁堢殑鏃т竷鐗涘煙鍚嶃€佸浘鐗囪寮€銆?

### Changed
- `OssImage` presign 澶辫触鍚庢寜 1s/3s/6s 閫€閬块噸璇曪紙鍏?3 娆★級锛岀綉缁滄姈鍔ㄦ垨鍚庣鐭殏閲嶅惎涓嶅啀瀵艰嚧姘镐箙瑁傚浘锛屽彲鑷剤鏃犻渶鍒锋柊銆?

## [4.4.5] - 2026-06-05

### Fixed
- SSE 瀹炴椂鎺ㄩ€佷慨澶嶏細`SseController` 鏀逛负浼樺厛鐢?`JwtDecoder` 楠岃瘉 RS256 token锛坅uth-server 鐢ㄦ埛锛夛紝闄嶇骇淇濈暀 HS256 璺緞锛堝井淇＄櫥褰曞吋瀹癸級锛涗慨澶嶅墠鎵€鏈?auth-server 鐢ㄦ埛 SSE 杩炴帴鎸佺画 401锛屽疄鏃舵洿鏂板畬鍏ㄥけ鏁堛€?

## [4.4.4] - 2026-06-05

### Fixed
- 绉婚櫎 nginx `pv` cookie 闂搁棬锛宍todo.5vvvl.top` 瀵规墍鏈夎瀹㈢洿鎺ュ彲璁块棶锛屼笉鍐嶉噸瀹氬悜鍒?`5vvvl.top`銆?

## [4.4.3] - 2026-06-05

### Fixed
- 淇瀛橀噺鍥剧墖 URL 浣跨敤杩囨湡涓冪墰娴嬭瘯鍩熷悕锛坄hd-bkt.clouddn.com`锛夊鑷?`ERR_CONNECTION_CLOSED` 鐨勯棶棰橈細`generatePresignedUrl` 浠庡瓨閲?URL 涓彁鍙?key锛岀敤褰撳墠閰嶇疆鍩熷悕閲嶅缓鍚庤繑鍥炵鍚嶉摼鎺ワ紝鍏煎浠绘剰鏃у煙鍚嶃€?
- `application-prod.yml` 涓?`base-url` 瀛楁鏇存涓?`domain`锛岃ˉ鍏?`presign-expire-seconds`锛?600s锛夈€?
- `OssConfig` 鏂板 `presignExpireSeconds` 瀛楁銆?

## [4.4.2] - 2026-06-05

### Changed
- 鏂囦欢瀛樺偍浠?AWS S3 SDK 鍒囨崲鍒颁竷鐗涗簯鍘熺敓 SDK锛坬iniu-java-sdk 7.19.0锛夈€?
- OSS 閰嶇疆瀛楁缁熶竴涓?`app.oss.{access-key,secret-key,bucket,domain,prefix}`锛岄€氳繃鐜鍙橀噺 `OSS_ACCESS_KEY`銆乣OSS_SECRET_KEY`銆乣QINIU_BUCKET`銆乣QINIU_DOMAIN`銆乣QINIU_PREFIX` 娉ㄥ叆銆?
- bucket 鍏紑璇伙紝鏂囦欢璁块棶鏀逛负鐩存帴杩斿洖 CDN 鍏紑 URL锛坄https://img.5vvvl.top/鈥锛夛紝绉婚櫎棰勭鍚嶉€昏緫銆?

### Fixed
- nginx pv 闂搁棬閲嶅畾鍚戝湴鍧€浠?`http://115.190.233.2/` 鏇存涓?`https://5vvvl.top/`銆?

## [4.4.1] - 2026-05-28

### Fixed
- Route uploaded OSS images through backend `/files/presign` before rendering, so task attachments, user avatars, and anime covers no longer depend on the temporary Qiniu test domain being browser-accessible.
- Extend `/files/presign` ownership checks to allow the current user's task images, avatar image, and non-deleted anime cover images.

## [4.4.0] 鈥?2026-05-26

### Added
- 杩愬姩绫诲瀷鍒嗙被锛氭柊澧?`sport_type` 瀛楁鍜?`upgrade-v4.5.sql`锛屼换鍔°€佹ā鏉裤€佸鍒躲€佸鍏ュ鍑哄拰 CSV 瀵煎嚭鍧囦繚鐣欒繍鍔ㄥ垎绫伙紝缁熻椤垫柊澧炶繍鍔ㄧ被鍨嬪垎甯冦€?
- 鏃ュ巻瑙嗗浘骞存湀蹇€熻烦杞細`CalendarView.vue` 椤堕儴鏂板骞翠唤/鏈堥€夋嫨鍣紝鍙洿鎺ヨ烦杞埌鎸囧畾鏈堜唤銆?
- 浠诲姟鏀寔 `priority` 浼樺厛绾у拰 `sort_order` 鎵嬪姩鎺掑簭锛涢椤典换鍔″崱鏄剧ず浼樺厛绾у苟鏀寔鍚屾棩鏈熷唴鎷栨嫿鎺掑簭銆?
- 浠诲姟鍥炴敹绔欙細鍒犻櫎杩涘叆鍥炴敹绔欙紝鍙仮澶嶏紱鏀寔鎵嬪姩娓呯┖锛屽苟鐢辫皟搴﹀櫒娓呯悊 30 澶╁墠鍒犻櫎鐨勪换鍔″強鍏宠仈鏁版嵁銆?
- 妯℃澘姣忔棩鑷姩鐢熸垚璋冨害锛氭瘡澶?00:05 涓烘墍鏈夊惎鐢ㄧ敤鎴风敓鎴愬綋澶╅€傜敤妯℃澘銆?
- 鏁版嵁搴撹縼绉昏剼鏈?`upgrade-v4.4.sql`锛岃ˉ鍏?`priority`銆乣sort_order` 鍙婃帓搴?鍥炴敹绔欑储寮曘€?
- 棣栭〉 URL 鐘舵€佸悓姝ワ細`date`銆乣filter`銆乣tagId` 浼氬啓鍏ヨ矾鐢?query锛屽埛鏂版垨鍒嗕韩閾炬帴鍚庢仮澶嶅綋鍓嶄换鍔¤鍥俱€?
- 棣栭〉蹇嵎閿細`Ctrl+K` 鑱氱劍鎼滅储銆乣Ctrl+Enter` 鎻愪氦浠诲姟鑽夌銆乣D` 璺冲洖浠婂ぉ銆?
- 鏂板缓浠诲姟鑽夌鑷姩淇濆瓨鍒?`localStorage`锛屽埛鏂板悗鍙仮澶嶆枃鏈€佹棩鏈熴€佽繍鍔ㄣ€佹彁閱掋€佷紭鍏堢骇銆佹爣绛惧拰閾炬帴鑽夌銆?
- `/settings` 鐢ㄦ埛璁剧疆椤碉細鏀寔淇敼瀵嗙爜銆佹煡鐪嬪井淇＄粦瀹氱姸鎬併€佺粦瀹氬井淇℃巿鏉?code 鍜岃В缁戝井淇°€?
- 绠＄悊鍚庡彴绯荤粺鎬昏涓庨€氱煡骞挎挱锛氭柊澧炵郴缁熸寚鏍囨帴鍙ｅ拰闈㈠悜鎵€鏈夊惎鐢ㄧ敤鎴风殑 `SYSTEM` 閫氱煡骞挎挱銆?

### Changed
- 棣栭〉杩涘叆鏃朵紭鍏堣鍙栬矾鐢?query 鍒濆鍖栫瓫閫夌姸鎬侊紝涓嶅啀鍥哄畾閲嶇疆涓哄綋澶┿€?

### Fixed
- `FileController.presign` 澧炲姞浠诲姟鍥剧墖鎵€鏈夋潈鏍￠獙锛屽彧鏈夊綋鍓嶇敤鎴锋湭鍒犻櫎浠诲姟涓嬬粦瀹氳繃鐨勫浘鐗?URL 鎵嶈兘鐢熸垚棰勭鍚嶈闂湴鍧€銆?
- 浠诲姟鍥炴敹绔欒繃鏈?鎵嬪姩娓呯┖鏃跺悓姝ユ竻鐞嗗瓙浠诲姟銆佸浘鐗囥€侀摼鎺ュ拰鏍囩鍏宠仈锛岄伩鍏嶉暱鏈熷鍎挎暟鎹€?
- 鍐版穱娣嬫崲绠楀垎閽熸暟缁熶竴涓?`AppConstants.MINUTES_PER_ICECREAM`锛岀Щ闄ゅ涓?Service 鍐呴噸澶嶅父閲忋€?

## [4.3.2] 鈥?2026-05-20

### Changed
- 浠?iPhone 14锛?90px锛変负鐩爣浼樺寲绉诲姩绔竷灞€锛氬鑸€佷换鍔¤緭鍏ャ€佷换鍔″崱鐗囥€佺暘鍓с€佺粺璁″拰閫氱煡椤甸潰鍦ㄧ獎灞忎笅鍑忓皯妯悜婧㈠嚭涓庢寜閽嫢鎸ゃ€?
- `AGENTS.md` / `CLAUDE.md` 鍚屾绉诲姩绔€傞厤绾﹀畾锛屾槑纭?iPhone 14 浣滀负褰撳墠鎵嬫満绔獙璇佸熀鍑嗐€?

## [4.3.1] 鈥?2026-05-19

### Changed
- 閮ㄧ讲鑴氭湰涓婄嚎鍓嶈嚜鍔ㄥ浠界敓浜у簱锛屽浠藉け璐ユ垨鐢熶骇 PostgreSQL 瀹瑰櫒鏈繍琛屾椂涓閮ㄧ讲銆?
- `AGENTS.md` / `CLAUDE.md` 琛ュ厖绾夸笂鏁版嵁鎭㈠浜嬫晠璁板綍銆侀儴缃插浠借鍒欏拰鐢熶骇搴撻槻鎶よ姹傘€?

### Fixed
- 淇鐣墽鍒楄〃鍓嶇璇诲彇 `/api/animes` 鍝嶅簲缁撴瀯鏃舵湭瑙ｅ寘 `groups` 瀵艰嚧椤甸潰绌虹櫧鐨勯棶棰樸€?

## [4.3.0] 鈥?2026-05-16

### Added
- 閭欢鏈嶅姟 `MailService` 鈥?鍩轰簬 `spring-boot-starter-mail`锛屽彂閫?HTML 鏍煎紡瀵嗙爜閲嶇疆閭欢锛堝吋瀹?163/QQ/Gmail SMTP锛?
- `app.mail.enabled` 寮€鍏筹細`false`锛堥粯璁わ級淇濇寔寮€鍙戞ā寮忚涓猴紝`true` 鏃堕€氳繃 SMTP 鍙戦€侀偖浠?
- `.env` / `.env.example` 鏂板 `MAIL_ENABLED / MAIL_HOST / MAIL_PORT / MAIL_USERNAME / MAIL_PASSWORD / MAIL_FROM / MAIL_FROM_NAME` 閰嶇疆椤?
- `AdminDto` 鎶界 鈥?Admin 鐩稿叧璇锋眰/鍝嶅簲 DTO 浠?`AdminController` 鍐呴儴绫绘彁鍗囦负鐙珛 DTO 鏂囦欢
- `TaskDto.TaskStats` record 鈥?浠诲姟缁熻鏁版嵁浠?`TaskService` 鍐呴儴绫昏縼鍑猴紝鍔犲叆 DTO 浣撶郴渚夸簬 SpringDoc 鏆撮湶

### Changed
- `spring-dotenv` 渚濊禆锛坴4.0.0锛? `spring-boot-maven-plugin` 閰嶇疆 `workingDirectory` 涓洪」鐩牴鐩綍锛宍mvn spring-boot:run` 鏃犻渶鎵嬪姩 `export` 鐜鍙橀噺
- `AuthService.forgotPassword()`锛氱敓浜х幆澧冿紙`MAIL_ENABLED=true`锛夎皟鐢?`MailService` 鍙戦€侀偖浠讹紝鍝嶅簲涓嶅啀杩斿洖 `resetUrl`锛涘紑鍙戠幆澧冧繚鎸佸師鏈夎涓猴紙閾炬帴鍐欐棩蹇?+ 鍝嶅簲杩斿洖锛?
- **`TaskService` 鎷嗗垎** 鈥?582 琛岀殑鏈嶅姟绫绘寜鑱岃矗鎷嗕负 `TaskQueryService`锛坙ist/get/stats/search 绛夊彧璇绘煡璇級+ `TaskMutationService`锛坈reate/update/toggle/delete/bulk 绛夊啓鎿嶄綔锛夛紝闄嶄綆鍗曟枃浠跺鏉傚害
- **Controller 鏀圭敤寮虹被鍨?DTO** 鈥?`FileController.presign` / `AnimeController` / `AuthController` / `NotificationController` 绛夋帴鍙ｇ殑 `Map<String, ?>` 鍝嶅簲鏀逛负鍏峰悕 DTO/record锛屽幓闄?`@Hidden` 鍏滃簳锛屽墠绔敓鎴愮殑 SDK 鐩存帴鍙楃泭
- 娴嬭瘯鍚屾閲嶅啓锛氭柊澧?`TaskQueryServiceTest`锛?3 鐢ㄤ緥锛? `TaskMutationServiceTest`锛?2 鐢ㄤ緥锛夛紝鏇存柊 `TaskControllerTest` 鍙?mock锛涘叏閲?135 鐢ㄤ緥閫氳繃

### Fixed
- `FileController.presign` 鏃?`Map.of("url", null)` 鍦?null 鍏ュ弬鏃?NPE 鐨?宸茬煡闄愬埗"娑堝け锛坮ecord 鍚堟硶鎵胯浇 null锛?

## [4.2.1] 鈥?2026-05-15

### Added
- 鍓嶅悗绔増鏈彿鍙 鈥?Masthead 鏄剧ず鍓嶇 `v4.2.1`锛宧over 灞曠ず鍚庣鐗堟湰锛堟潵鑷?`/api/health.data.version`锛?
- 鍚庣 `/health` 鍝嶅簲鏂板 `version` 瀛楁锛岀敱 spring-boot-maven-plugin 鐨?`build-info` 鐩爣鑷姩鍐欏叆 `META-INF/build-info.properties`
- 鍓嶇鏋勫缓鏈熼€氳繃 `vite.config.ts` 鐨?`define` 娉ㄥ叆 `__APP_VERSION__`锛屼笌 `package.json#version` 鍚屾
- 鍚屾鍓嶇 `package.json#version`锛屼笌鍚庣 `pom.xml` 淇濇寔涓€鑷?

### Changed
- `deploy.ps1` 鏀硅繘锛?
  - 闈炰氦浜掓ā寮忎笅 `Read-Host` 鑷姩榛樿閫氳繃锛堜笉鍐嶅崱 NonInteractive 鎶ラ敊锛?
  - tag 宸插瓨鍦ㄦ椂璺宠繃 release commit + retag锛岄伩鍏嶉噸澶?
  - CHANGELOG 妫€鏌ユ敼鐪嬫渶杩?10 涓?commit + 宸ヤ綔鍖猴紝瑕嗙洊"鍏?commit 鍐嶉儴缃?鐨勬儏褰?
- `CLAUDE.md` 鏍℃锛氬仴搴锋鏌ユ纭叆鍙ｄ负 `http://115.190.233.2:3000/api/health`锛堢粡鍓嶇 nginx 鍙嶄唬锛涘悗绔?8080 鏈毚闇插涓绘満锛?

### Fixed
- `SseController` 鍦?token 鏃犳晥鏃舵敼鎶?`UnauthorizedException`锛岃 GlobalExceptionHandler 杩斿洖 401锛涗箣鍓嶆姏 `IllegalArgumentException` 浼氫互 5xx 鍏ㄦ爤閿欒姹℃煋鏃ュ織

## [4.2.0] 鈥?2026-05-15

### Added
- 浠诲姟绾у畾鏃舵彁閱?鈥?`Task` 鏂板 `remindAt` / `remindedAt` / `reminderEnabled` 瀛楁
- 鎻愰啋璋冨害 鈥?`ReminderScheduler` 姣忓垎閽熸壂鎻忓埌鏈熶换鍔★紝`ReminderMessage` 鏀寔 `DAILY` / `TASK` 鍙屾ā寮?
- `TaskMapper.selectDueReminderTasks` 鏌ヨ + 閮ㄥ垎绱㈠紩 `idx_tasks_due_reminders`
- `schema.sql` 琛ュ叏 `user_wechat_bindings` 琛?DDL锛坴4.1 閬楃暀锛?
- `AGENTS.md` 鈥?Codex 鍗忎綔涓婁笅鏂囨枃妗ｏ紝涓?`CLAUDE.md` 鍚屾鍙屽啓绾﹀畾
- 鏁版嵁搴撹縼绉昏剼鏈?`upgrade-v4.2.sql`

### Changed
- 浠诲姟鍗＄墖 / 杈撳叆妗?UI 澶у箙閲嶆瀯锛坄TaskItem.vue`銆乣TaskCompose.vue`銆乣Masthead.vue`銆乣App.vue`銆乣global.css`锛?
- 鍓嶇绫诲瀷涓?SDK 閲嶆柊鐢熸垚锛坄openapi.json` + `api/generated/*`锛夛紝瑕嗙洊 reminder 鏂板瓧娈?
- `CLAUDE.md` 椤堕儴鏂板 "鍗忎綔绾﹀畾" 娈碉紝绾︽潫 Codex / Claude Code 鍙屼晶鏂囨。鍚屾

### Fixed
- 瀵嗙爜閲嶇疆閾炬帴涓嶅啀纭紪鐮?`localhost:5173` 鈥?`AuthService` 鏀硅 `app.frontend-base-url`锛坉ev 榛樿 `localhost:5173`锛宲rod 榛樿 `http://115.190.233.2:3000`锛?
- 閫氱煡绫诲瀷澶у皬鍐欓敊浣?鈥?`NotificationView` 鏀圭敤澶у啓 key 涓庡悗绔?`TASK_REMINDER` / `TASK_COMPLETED` / `SYSTEM` / `BULK_ACTION` 鏋氫妇瀵归綈

## [4.1.0] 鈥?2026-05-11

### Added
- 鍏紬鍙?OAuth 鐧诲綍 鈥?`POST /auth/wechat-mp-login`锛岄€氳繃寰俊缃戦〉鎺堟潈 code 鎹㈠彇 JWT
- 寰俊娑堟伅鍥炶皟 鈥?`WechatCallbackController`锛屾敮鎸佹湇鍔″櫒绛惧悕楠岃瘉銆佸叧娉ㄥ洖澶嶃€佸叧閿瘝鏌ヨ
- 妯℃澘娑堟伅鎺ㄩ€?鈥?`ReminderConsumer` 鎺ュ叆鍏紬鍙锋ā鏉挎秷鎭紝宸茬粦瀹氱敤鎴锋敹鍒版瘡鏃ヤ换鍔℃彁閱?
- 鐢ㄦ埛澶氬钩鍙扮粦瀹?鈥?`user_wechat_bindings.app_type` 瀛楁鍖哄垎 `miniprogram` / `mp`
- 鐧诲綍椤靛井淇℃寜閽?鈥?`LoginView.vue` 鏂板缁胯壊銆屽井淇′竴閿櫥褰曘€嶆寜閽?+ OAuth 鍥炶皟澶勭悊
- 绉诲姩绔揩鎹峰叆鍙?鈥?鎵嬫満绔簳閮ㄦ柊澧炴ā鏉?鏍囩/澶囦唤/鐣墽/缁熻鎸夐挳鏍?

### Fixed
- 鏃ュ巻 500 閿欒 鈥?`CalendarView.loadMonth()` 鏈堟湯鏃ユ湡鏀圭敤 `new Date().getDate()` 璁＄畻
- Swagger UI 鎶ラ敊 鈥?`main.ts` 娣诲姞 `Object.hasOwn` polyfill锛堝井淇℃棫鐗?Chromium 鍏煎锛?
- Masthead 鍥炬爣涓嶅彲瑙?鈥?Bootstrap Icons 鏇挎崲涓哄唴鑱?SVG锛堝井淇?WebView 涓嶅姞杞藉閮ㄥ瓧浣撴枃浠讹級
- Masthead 绉诲姩绔孩鍑?鈥?640px 浠ヤ笅鏀逛负妯悜婊氬姩
- TaskItem 淇℃伅婧㈠嚭 鈥?640px 浠ヤ笅鏂囧瓧涓庡厓鏁版嵁鍨傜洿鍫嗗彔

### Changed
- 鎻愬彇 `loginByWechatOpenid()` 涓哄叡鐢ㄦ柟娉曪紝琚皬绋嬪簭鍜屽叕浼楀彿鐧诲綍澶嶇敤
- 鍗囩骇 `user_wechat_bindings` 琛ㄧ粨鏋勶紙`upgrade-v4.3.sql`锛?

[4.1.0]: https://github.com/user/todo/compare/v4.1.0...HEAD
