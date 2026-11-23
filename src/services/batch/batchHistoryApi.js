import { ApiRequest } from '@/services/apiRequest.js';

export async function fetchBatchHistory({ type = '', status = '', signal } = {}) {
	const response = await ApiRequest.get('common/btch', {
		params: { type: type || undefined, status: status || undefined },
		signal,
		throwHttpErrors: false,
	});
	if (!response.ok) throw new Error(`배치 이력을 불러오지 못했습니다. (HTTP ${response.status})`);
	const body = await response.json();
	if (body.code !== 200 || (body.data !== null && !Array.isArray(body.data))) {
		throw new Error('배치 이력 응답 형식이 올바르지 않습니다.');
	}
	return (body.data ?? []).sort(
		(a, b) => String(b.returnedAt ?? '').localeCompare(String(a.returnedAt ?? '')) || Number(b.historyId) - Number(a.historyId)
	);
}
