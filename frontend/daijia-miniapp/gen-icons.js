/**
 * 生成代驾小程序所需的 tabBar 图标及其他静态图片
 * 使用 Node.js 内置 zlib，无需额外依赖
 */
const zlib = require('zlib');
const fs   = require('fs');
const path = require('path');

const OUT_DIR = path.join(__dirname, 'src/static/icons');

/* ---------- 底层 PNG 生成 ---------- */
function crc32(buf) {
  let c = 0xffffffff;
  const table = (() => {
    const t = new Uint32Array(256);
    for (let i = 0; i < 256; i++) {
      let v = i;
      for (let j = 0; j < 8; j++) v = (v & 1) ? 0xedb88320 ^ (v >>> 1) : v >>> 1;
      t[i] = v;
    }
    return t;
  })();
  for (let i = 0; i < buf.length; i++) c = table[(c ^ buf[i]) & 0xff] ^ (c >>> 8);
  return (c ^ 0xffffffff) >>> 0;
}

function chunk(type, data) {
  const tb  = Buffer.from(type, 'ascii');
  const len = Buffer.alloc(4); len.writeUInt32BE(data.length);
  const crcBuf = Buffer.concat([tb, data]);
  const crcVal = Buffer.alloc(4); crcVal.writeUInt32BE(crc32(crcBuf));
  return Buffer.concat([len, tb, data, crcVal]);
}

/**
 * 生成 RGBA PNG
 * pixels: Uint8Array, 每像素 4 字节 (R,G,B,A)，行优先
 */
function makePNG(w, h, pixels) {
  const sig  = Buffer.from([137,80,78,71,13,10,26,10]);
  const ihdr = chunk('IHDR', Buffer.from([
    0,0,0,w>>0, 0,0,0,h>>0,
    8, 6,       // 8-bit RGBA
    0, 0, 0
  ]));

  const raw = [];
  for (let y = 0; y < h; y++) {
    raw.push(0); // filter None
    for (let x = 0; x < w; x++) {
      const i = (y * w + x) * 4;
      raw.push(pixels[i], pixels[i+1], pixels[i+2], pixels[i+3]);
    }
  }
  const idat = chunk('IDAT', zlib.deflateSync(Buffer.from(raw)));
  const iend = chunk('IEND', Buffer.alloc(0));
  return Buffer.concat([sig, ihdr, idat, iend]);
}

/* ---------- 绘图函数 ---------- */
const W = 81;

function newCanvas() {
  return new Uint8Array(W * W * 4); // 全透明
}

function setPixel(px, x, y, r, g, b, a = 255) {
  if (x < 0 || x >= W || y < 0 || y >= W) return;
  const i = (y * W + x) * 4;
  px[i]=r; px[i+1]=g; px[i+2]=b; px[i+3]=a;
}

function fillRect(px, x1, y1, x2, y2, r, g, b, a = 255) {
  for (let y = y1; y <= y2; y++)
    for (let x = x1; x <= x2; x++)
      setPixel(px, x, y, r, g, b, a);
}

function fillCircle(px, cx, cy, rad, r, g, b, a = 255) {
  for (let y = cy - rad; y <= cy + rad; y++)
    for (let x = cx - rad; x <= cx + rad; x++)
      if ((x-cx)**2 + (y-cy)**2 <= rad**2)
        setPixel(px, x, y, r, g, b, a);
}

function strokeRect(px, x1, y1, x2, y2, thick, r, g, b, a = 255) {
  fillRect(px, x1, y1, x2, y1+thick-1, r,g,b,a);
  fillRect(px, x1, y2-thick+1, x2, y2, r,g,b,a);
  fillRect(px, x1, y1, x1+thick-1, y2, r,g,b,a);
  fillRect(px, x2-thick+1, y1, x2, y2, r,g,b,a);
}

/* ---------- 图标设计 ---------- */

// 首页图标 (房子形状)
function drawHome(px, r, g, b) {
  const cx = 40;
  // 屋顶三角形
  for (let y = 15; y <= 38; y++) {
    const half = Math.round((y - 15) * 22 / 23);
    fillRect(px, cx - half, y, cx + half, y, r,g,b);
  }
  // 房身
  fillRect(px, 22, 38, 58, 62, r,g,b);
  // 门
  fillRect(px, 33, 48, 47, 62, 255,255,255);
}

// 订单图标 (文档形状)
function drawOrder(px, r, g, b) {
  // 纸张背景
  fillRect(px, 18, 12, 62, 68, r,g,b);
  // 折角
  fillRect(px, 52, 12, 62, 24, 255,255,255,200);
  fillRect(px, 52, 12, 62, 24, r,g,b,120);
  // 横线
  fillRect(px, 26, 28, 54, 31, 255,255,255);
  fillRect(px, 26, 38, 54, 41, 255,255,255);
  fillRect(px, 26, 48, 44, 51, 255,255,255);
}

// 用户图标 (人物轮廓)
function drawUser(px, r, g, b) {
  // 头
  fillCircle(px, 40, 24, 13, r,g,b);
  // 身体
  for (let y = 42; y <= 68; y++) {
    const spread = Math.min(22, Math.round((y - 42) * 0.8 + 8));
    fillRect(px, 40 - spread, y, 40 + spread, y, r,g,b);
  }
}

/* ---------- 生成所有图标 ---------- */

const NORMAL   = [0x7a, 0x7e, 0x83]; // #7a7e83 灰色
const ACTIVE   = [0x40, 0x9e, 0xff]; // #409EFF 蓝色

const icons = [
  { name: 'tab-home',         draw: drawHome,  color: NORMAL },
  { name: 'tab-home-active',  draw: drawHome,  color: ACTIVE },
  { name: 'tab-order',        draw: drawOrder, color: NORMAL },
  { name: 'tab-order-active', draw: drawOrder, color: ACTIVE },
  { name: 'tab-user',         draw: drawUser,  color: NORMAL },
  { name: 'tab-user-active',  draw: drawUser,  color: ACTIVE },
];

icons.forEach(({ name, draw, color }) => {
  const px = newCanvas();
  draw(px, color[0], color[1], color[2]);
  const buf = makePNG(W, W, px);
  const out = path.join(OUT_DIR, `${name}.png`);
  fs.writeFileSync(out, buf);
  console.log(`✓ ${name}.png  (${buf.length} bytes)`);
});

// 也生成 marker 图标和默认头像
const imagesDir = path.join(__dirname, 'src/static/images');
if (!fs.existsSync(imagesDir)) fs.mkdirSync(imagesDir, { recursive: true });

// 起点标记 (蓝点)
const markerStart = newCanvas();
fillCircle(markerStart, 40, 40, 20, 0x40, 0x9e, 0xff);
fillCircle(markerStart, 40, 40, 10, 255, 255, 255);
fs.writeFileSync(path.join(__dirname, 'src/static/icons/marker-start.png'), makePNG(W, W, markerStart));
console.log('✓ marker-start.png');

// 终点标记 (红点)
const markerEnd = newCanvas();
fillCircle(markerEnd, 40, 40, 20, 0xf5, 0x6c, 0x6c);
fillCircle(markerEnd, 40, 40, 10, 255, 255, 255);
fs.writeFileSync(path.join(__dirname, 'src/static/icons/marker-end.png'), makePNG(W, W, markerEnd));
console.log('✓ marker-end.png');

// 默认头像
const avatar = newCanvas();
fillCircle(avatar, 40, 40, 40, 0xc0, 0xc4, 0xcc);
fillCircle(avatar, 40, 26, 14, 255, 255, 255);
for (let y = 44; y <= 76; y++) {
  const s = Math.min(24, Math.round((y-44)*0.8+8));
  fillRect(avatar, 40-s, y, 40+s, y, 255,255,255);
}
fs.writeFileSync(path.join(imagesDir, 'default-avatar.png'), makePNG(W, W, avatar));
console.log('✓ default-avatar.png');

console.log('\n所有图标已生成完毕！');
