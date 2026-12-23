<template>
  <view class="page">
    <view class="band">
      <text class="eyebrow">LIVE / 01</text>
      <text class="head">{{ target === 'group' ? '周末读书会' : '与' + names[target] + '聊天' }}</text>
      <text class="text">{{ status }} · 当前身份 {{ names[me] }}</text>
    </view>
    <view class="spread">
      <text class="hint">新开一个标签页切换为另一位成员</text>
      <button class="btn" @click="switchUser">切换身份</button>
    </view>
    <view class="row">
      <button v-for="key in channels" :key="key" :class="['btn',{on:target===key}]" @click="open(key)">
        {{ key==='group' ? '群聊' : names[key] }}
      </button>
    </view>
    <scroll-view class="thread" scroll-y :scroll-into-view="anchor">
      <text v-if="!lines.length" class="hint">暂无消息，发一句问候吧。</text>
      <view v-for="line in lines" :key="line.id" :id="'m'+line.id" :class="['message',{mine:line.sender===me}]">
        <text class="hint">{{ names[line.sender] }} · #{{ line.id }}</text>
        <text class="text bubble">{{ line.body }}</text>
      </view>
    </scroll-view>
    <view class="row">
      <input class="field grow" v-model="draft" placeholder="输入消息" maxlength="500" @confirm="send" />
      <button class="btn on" :disabled="!ready" @click="send">发送</button>
    </view>
    <text class="hint">重新连接会同步本会话最近 50 条消息。演示身份共用本机数据。</text>
  </view>
</template>

<script setup>
import { computed, ref, onMounted, onBeforeUnmount, nextTick } from 'vue'

const names = { lin: '林青', yu: '余夏', mo: '莫然' }
const users = Object.keys(names)
const me = ref('lin')
const target = ref('group')
const channels = computed(() => ['group', ...users.filter(id => id !== me.value)])
const lines = ref([])
const anchor = ref('')
const status = ref('连接中')
const ready = ref(false)
const draft = ref('')
const root = import.meta.env.VITE_WS || 'ws://127.0.0.1:8094/ws'
let socket
let timer
let version = 0

function connect() {
  const current = ++version
  clearTimeout(timer)
  socket?.close({})
  ready.value = false
  status.value = '连接中'
  const channel = uni.connectSocket({ url: root+'/'+target.value+'/'+me.value, complete() {} })
  socket = channel
  let first = true
  channel.onOpen(() => {
    if (current !== version) return
    status.value = '在线'
    ready.value = true
  })
  channel.onMessage(({data}) => {
    if (current !== version) return
    const packet = JSON.parse(data)
    lines.value = first ? packet : [...lines.value,...packet].slice(-50)
    first = false
    nextTick(() => {
      const end = lines.value[lines.value.length-1]
      anchor.value = end ? 'm'+end.id : ''
    })
  })
  function retry() {
    if (current !== version) return
    status.value = '连接中断，正在重试'
    ready.value = false
    clearTimeout(timer)
    timer = setTimeout(connect, 3000)
  }
  channel.onClose(retry)
  channel.onError(retry)
}

function open(key) {
  target.value = key
  lines.value = []
  draft.value = ''
  connect()
}
function switchUser() {
  me.value = users[(users.indexOf(me.value)+1)%users.length]
  open('group')
}
function send() {
  if (!ready.value || !draft.value.trim()) return
  const body = draft.value.trim()
  const tag = Date.now()+'-'+Math.random().toString(36).slice(2)
  socket.send({
    data: JSON.stringify({tag,body}),
    success() { if (draft.value.trim()===body) draft.value = '' },
    fail() { status.value = '发送失败，请重试' }
  })
}
onMounted(connect)
onBeforeUnmount(() => {
  ++version
  clearTimeout(timer)
  socket?.close({})
})
</script>

<style>
.thread { height:42vh; }
.message { margin:12px 0; display:flex; flex-direction:column; align-items:flex-start; }
.mine { align-items:flex-end; }
.bubble { max-width:80%; padding:10px 14px; background:#fff; border-radius:14px; }
.mine .bubble { color:white; background:#354bc1; }
</style>
