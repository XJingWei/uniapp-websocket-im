# IM 即时通讯源码 · WebSocket 单聊与群聊

从群里聊到私信，两个页面就能看清消息发给了谁。这个即时通讯示例面向社区私信、兴趣群聊和在线聊天小程序，提供真实的 WebSocket 双向通信，消息保存在本地 H2 数据库。

**本仓库能跑通的流程**　进入群聊 → 切换另一位成员 → 发送私信 → 返回群聊 → 重连查看历史

uni-app · Vue 3 · 微信小程序 · H5 · Java 17 · Spring Boot · H2

[快速开始](#快速开始) · [技术说明](docs/design.md) · [GitHub](https://github.com/XJingWei/uniapp-websocket-im) · [Gitee](https://gitee.com/hjw_Blog/uniapp-websocket-im) · [English](README.en.md)

## 友猫产品演示与体验

[直接打开 H5](https://m.youmao.pro/) · [下载友猫 App](https://app.youmao.pro/) · [友猫 Web 入口](https://www.youmao.pro/) · [产品官网](https://www.chongyou.info/) · [功能文档](https://www.yuque.com/ecvnlg/bi6m7t)

<table>
  <thead>
    <tr>
      <th>App 体验（Android / iOS）</th>
      <th>手机 H5 体验</th>
      <th>微信小程序体验</th>
      <th>微信联系</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><a href="https://app.youmao.pro/"><img src="./docs/product/app-qr.png" alt="友猫 App 下载与体验二维码" width="126"></a></td>
      <td align="center"><a href="https://m.youmao.pro/"><img src="./docs/product/h5-qr.png" alt="友猫 H5 体验二维码" width="126"></a></td>
      <td align="center"><img src="./docs/product/mini-qr.jpg" alt="友猫微信小程序体验码" width="126"></td>
      <td align="center"><img src="./docs/product/wechat.png" alt="友猫微信联系二维码" width="144"></td>
    </tr>
  </tbody>
</table>

**体验建议**　打开 H5 后按页面提示登录。打开友猫消息页，看看会话列表、聊天窗口和个人主页之间如何切换。下方第二张产品长图也展示了消息与即时通讯界面。

友猫完整产品使用 uni-app 前端与 Java Spring Boot 微服务架构，覆盖社区动态、话题圈子、问答、互动消息与 IM 即时通讯。上方体验入口和下方产品图展示友猫。本仓库是独立编写的单服务教学示例，不包含友猫商业系统源码。

![友猫真实产品首页，展示发现入口、社区内容流、常用功能和底部导航](./docs/product/youmao-preview.webp)

## 快速开始

准备 JDK 17、Maven 和 Node.js 22 或更高版本。先启动后端。

```bash
git clone https://github.com/XJingWei/uniapp-websocket-im.git
cd uniapp-websocket-im
mvn spring-boot:run
```

在项目根目录另开一个终端，启动 uni-app 页面。

```bash
npm ci
npm run dev:h5
```

打开 [本地 H5](http://127.0.0.1:4184/)。后端只监听本机 `127.0.0.1:8094`，H2 数据保存在项目的 `data/` 下。示例不用注册账号，也不连接友猫线上服务。

## 动手体验

1. 在两个浏览器标签页打开同一个本地 H5 地址。第一个页面保留「林青」，第二个页面点一次「切换身份」变成「余夏」。
2. 两边都停在「群聊」，发送一句“今天读哪本书？”，另一页应立即收到。
3. 第一个页面点「余夏」，第二个页面点「林青」。发一条私信，再返回群聊。群里只显示第一条消息。
4. 刷新页面，重新选择同一身份和会话。服务端会按时间顺序回放最近 50 条，连接中断时页面每 3 秒尝试重连。

> 本地演示只实现文本聊天和最近 50 条消息回放，未实现真实身份鉴权、端到端加密、离线推送、音视频通话或多实例分发。请勿发送私人信息。

## 功能与接口

| 操作 | 实现 |
| --- | --- |
| 群聊 | 两个客户端都连接 `/ws/group/{user}`，新消息只广播到这个房间 |
| 双人会话 | 两人分别连接 `/ws/yu/lin` 和 `/ws/lin/yu`，服务端将双方标识排序后生成同一会话 |
| 历史同步 | 接入时先回放最近 50 条记录，后续消息增量送达 |
| 消息去重 | 由会话、发送者和客户端消息标识组成唯一键 |

**[WebSocket 单聊和群聊如何分开，重连怎样补消息？](docs/design.md)**

[前端页面](src/pages/index.vue) · [服务端实现](src/main/java/dev/samples/chat/ChatHub.java) · [数据表](src/main/resources/schema.sql) · [自动化测试](src/test/java/dev/samples/chat/ChatHubTest.java)

## 测试与多端构建

```bash
mvn verify
npm run build:h5
npm run build:mp-weixin
```

H5 构建目录为 `dist/build/h5`。用微信开发者工具导入 `dist/build/mp-weixin`，填入自己的 AppID。真机调试时，先配置自己的 WSS 地址（环境变量 `VITE_WS`，含 `/ws`）和小程序合法域名，再重新构建。正式部署需要改造演示身份、权限与服务端来源配置。

## 更多社区开发示例

- 校园墙小程序源码 · 表白墙、失物招领与匿名投稿 · [GitHub](https://github.com/XJingWei/uniapp-campus-wall) · [Gitee](https://gitee.com/hjw_Blog/uniapp-campus-wall)
- 知识付费圈子源码 · 付费社群、会员专栏与内容试读 · [GitHub](https://github.com/XJingWei/springboot-paid-circle) · [Gitee](https://gitee.com/hjw_Blog/springboot-paid-circle)
- 图文笔记社区源码 · 双列瀑布流与收藏夹 · [GitHub](https://github.com/XJingWei/uniapp-social-notes) · [Gitee](https://gitee.com/hjw_Blog/uniapp-social-notes)

## 许可

本仓库示例代码采用 [MIT 许可](LICENSE)。产品名称、图片、二维码及线上产品的相关权利由原权利人保留。

## 友猫 V2 完整产品界面

两张长图直接展示首页、动态广场、圈子、个人中心、即时通讯与运营模块。

![友猫社区 V2 产品界面长图一，包括首页、动态广场、话题与圈子](./docs/product/youmao-v2-1.webp)

![友猫社区 V2 产品界面长图二，包括个人中心、消息、即时通讯和运营模块](./docs/product/youmao-v2-2.webp)
