export async function fetchBatchHistory({ type = '', status = '', signal } = {}) {
	const baseUrl = import.meta.env.VITE_BASE_API;
	if (!baseUrl) throw new Error('API 주소가 설정되지 않았습니다.');
	const apiBase = import.meta.env.DEV ? new URL(baseUrl, window.location.origin).pathname : baseUrl;
	const url = new URL(`${apiBase.replace(/\/$/, '')}/common/btch`, window.location.origin);
	if (type) url.searchParams.set('type', type);
	if (status) url.searchParams.set('status', status);
	const response = await fetch(url, { signal, headers: { Accept: 'application/json' } });
	if (!response.ok) throw new Error(`배치 이력을 불러오지 못했습니다. (HTTP ${response.status})`);
	const body = await response.json();
	if (body.code !== 200 || (body.data !== null && !Array.isArray(body.data))) {
		throw new Error('배치 이력 응답 형식이 올바르지 않습니다.');
	}
	return (body.data ?? []).sort(
		(a, b) => String(b.returnedAt ?? '').localeCompare(String(a.returnedAt ?? '')) || Number(b.historyId) - Number(a.historyId)
	);
}
