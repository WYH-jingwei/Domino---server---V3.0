/** 发音检验健康检查（手册 1.4） */
const base = process.env.API_BASE || "http://localhost:8080";
const res = await fetch(`${base}/api/v1/pronunciation/health`);
console.log("status=", res.status);
process.exit(res.ok ? 0 : 1);
