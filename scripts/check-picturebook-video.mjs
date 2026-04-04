/** 绘本视频任务检测（手册 1.3） */
const base = process.env.API_BASE || "http://localhost:8080";
const token = process.env.TOKEN || "";
const create = await fetch(`${base}/api/video/jobs`, {
  method: "POST",
  headers: {
    "Content-Type": "application/json",
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  },
  body: JSON.stringify({ text: "A cat runs in the garden.", style: "storybook" }),
});
const job = await create.json().catch(() => ({}));
const jobId = job?.jobId || job?.id;
if (!create.ok || !jobId) {
  console.log(JSON.stringify({ createStatus: create.status, job }, null, 2));
  process.exit(1);
}
const status = await fetch(`${base}/api/video/jobs/${jobId}`, {
  headers: token ? { Authorization: `Bearer ${token}` } : {},
});
console.log(
  JSON.stringify({ createStatus: create.status, pollStatus: status.status, jobId }, null, 2),
);
process.exit(status.ok ? 0 : 1);
