# WebSocket chat for uni-app

Open two browser tabs to exchange group messages and direct messages. Switch the second identity, select the opposite peer and test replay, room separation and deduplication. Sessions use selectable demo names and are not private accounts.

This standalone learning project pairs a uni-app / Vue 3 frontend with a Spring Boot and H2 service. It uses synthetic data and local demo identities. Use it on your development machine only.

[Full Youmao product](https://www.chongyou.info/) · [Mobile web](https://m.youmao.pro/) · [App download](https://app.youmao.pro/) · [体验二维码与中文介绍](README.md#友猫产品演示与体验)

## Run locally

Start the Java 17 API with `mvn spring-boot:run`. In the same directory in another terminal, run `npm ci` and `npm run dev:h5` using Node.js 22+. Open http://127.0.0.1:4184/. The service listens on port 8094.

Run `mvn verify`, `npm run build:h5` and `npm run build:mp-weixin` to test and compile both clients.

[Technical notes](docs/design.md) · [MIT sample code](LICENSE). Product imagery, QR codes and the hosted service are excluded.
