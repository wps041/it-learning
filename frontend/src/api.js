export async function api(path, { method = 'GET', data, ...options } = {}) {
  const response = await fetch('/api' + path, {
    ...options,
    method,
    ...(data === undefined ? {} : {
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    }),
  })

  if (!response.ok) {
    const error = await response.json().catch(() => ({}))
    throw Object.assign(new Error(error.message || '请求失败，请稍后重试'), { status: response.status })
  }
  return response.status === 204 ? null : response.json()
}

export function send(path, data = {}) {
  return api(path, { method: 'POST', data })
}
