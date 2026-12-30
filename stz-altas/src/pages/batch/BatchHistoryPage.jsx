import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowLeft, History, RefreshCw } from 'lucide-react';
import { Button } from '@/components/ui/button';
import ThemeSwitch from '@/components/ThemeSwitch';
import useTheme from '@/hooks/useTheme';
import { fetchBatchHistory } from '@/services/batch/batchHistoryApi';

const columns = [
	['historyId', 'ID'],
	['historyName', '이력명'],
	['type', '유형'],
	['status', '상태'],
	['returnedAt', '반환 시각'],
	['targetTable', '대상 테이블'],
	['methodSignature', '실행 메서드'],
];

function displayValue(row, key) {
	const value = row[key];
	if (value == null || value === '') return '—';
	if (key === 'returnedAt') return String(value).replace('T', ' ');
	if (key === 'status' && value === 'RETURNED') return '정상 반환 (RETURNED)';
	return String(value);
}

export default function BatchHistoryPage() {
	const { theme, setTheme } = useTheme();
	const [type, setType] = useState('');
	const [status, setStatus] = useState('');
	const [query, setQuery] = useState({ type: '', status: '' });
	const [result, setResult] = useState({ rows: [], loading: true, error: '' });
	const [page, setPage] = useState(1);
	const pageSize = 20;

	useEffect(() => {
		const controller = new AbortController();
		fetchBatchHistory({ ...query, signal: controller.signal })
			.then(rows => {
				if (!controller.signal.aborted) setResult({ rows, loading: false, error: '' });
			})
			.catch(error => {
				if (!controller.signal.aborted) setResult({ rows: [], loading: false, error: error.message });
			});
		return () => controller.abort();
	}, [query]);

	function search(event) {
		event.preventDefault();
		setResult({ rows: [], loading: true, error: '' });
		setPage(1);
		setQuery({ type, status });
	}

	const pageCount = Math.max(1, Math.ceil(result.rows.length / pageSize));
	const selectClass = 'h-10 w-full rounded-md border bg-background px-3 text-sm focus-visible:outline-2 focus-visible:outline-ring';

	return (
		<main className="theme-surface min-h-dvh bg-muted/30 px-4 py-6 text-foreground md:px-8 md:py-10">
			<div className="mx-auto max-w-7xl space-y-6">
				<header className="flex flex-wrap items-center justify-between gap-4">
					<Button asChild variant="ghost">
						<Link to="/">
							<ArrowLeft />
							지도로 돌아가기
						</Link>
					</Button>
					<ThemeSwitch theme={theme} setTheme={setTheme} />
				</header>
				<div className="flex items-center gap-3">
					<div className="rounded-xl border bg-background p-3">
						<History className="size-6" />
					</div>
					<div>
						<h1 className="text-2xl font-semibold tracking-tight">배치 이력</h1>
						<p className="mt-1 text-sm text-muted-foreground">유형과 상태로 실행 이력을 조회합니다.</p>
					</div>
				</div>
				<form onSubmit={search} className="flex flex-wrap items-end gap-4 rounded-xl border bg-card p-5">
					<label className="flex min-w-40 flex-1 flex-col gap-2 text-sm font-medium">
						유형
						<select className={selectClass} value={type} onChange={event => setType(event.target.value)}>
							<option value="">전체 유형</option>
							<option value="API">API</option>
							<option value="BATCH">BATCH</option>
							<option value="SCHEDULER">SCHEDULER</option>
						</select>
					</label>
					<label className="flex min-w-40 flex-1 flex-col gap-2 text-sm font-medium">
						상태
						<select className={selectClass} value={status} onChange={event => setStatus(event.target.value)}>
							<option value="">전체 상태</option>
							<option value="RETURNED">정상 반환 (RETURNED)</option>
						</select>
					</label>
					<Button type="submit" size="lg" disabled={result.loading}>
						<RefreshCw className={result.loading ? 'animate-spin' : ''} />
						{result.loading ? '조회 중' : '조회 / 새로고침'}
					</Button>
				</form>
				<p className="text-sm text-muted-foreground">RETURNED는 메서드의 정상 반환을 의미하며, 배치 Job의 완료 여부와는 다를 수 있습니다.</p>
				<section aria-label="배치 이력 목록" aria-busy={result.loading} className="overflow-hidden rounded-xl border bg-card">
					<div className="flex items-center justify-between border-b px-5 py-4">
						<h2 className="font-semibold">조회 결과</h2>
						<span className="text-sm text-muted-foreground" aria-live="polite">
							{result.loading ? '불러오는 중…' : `${result.rows.length.toLocaleString()}건 · 최신순`}
						</span>
					</div>
					{result.error ? (
						<div role="alert" className="p-10 text-center text-destructive">
							{result.error}
							<p className="mt-2 text-sm">연결 상태를 확인하고 조회 버튼으로 다시 시도해 주세요.</p>
						</div>
					) : result.loading ? (
						<p role="status" className="p-12 text-center text-muted-foreground">
							배치 이력을 불러오고 있습니다.
						</p>
					) : result.rows.length === 0 ? (
						<p role="status" className="p-12 text-center text-muted-foreground">
							조회 조건에 해당하는 배치 이력이 없습니다.
						</p>
					) : (
						<div className="overflow-x-auto">
							<table className="w-full text-left text-sm">
								<caption className="sr-only">반환 시각 최신순 배치 이력</caption>
								<thead className="bg-muted/50 text-muted-foreground">
									<tr>
										{columns.map(([key, label]) => (
											<th key={key} scope="col" className="whitespace-nowrap px-5 py-3 font-medium">
												{label}
											</th>
										))}
									</tr>
								</thead>
								<tbody>
									{result.rows.slice((page - 1) * pageSize, page * pageSize).map(row => (
										<tr key={row.historyId} className="border-t hover:bg-muted/30">
											{columns.map(([key]) => (
												<td
													key={key}
													className={`px-5 py-4 ${key === 'methodSignature' ? 'min-w-64 max-w-96 break-all font-mono text-xs' : 'whitespace-nowrap'}`}
												>
													{displayValue(row, key)}
												</td>
											))}
										</tr>
									))}
								</tbody>
							</table>
						</div>
					)}
					{!result.loading && !result.error && result.rows.length > 0 && (
						<nav aria-label="이력 페이지" className="flex items-center justify-between gap-3 border-t p-4">
							<span className="text-sm text-muted-foreground">
								{page} / {pageCount} 페이지
							</span>
							<div className="flex gap-2">
								<Button variant="outline" disabled={page === 1} onClick={() => setPage(value => value - 1)}>
									이전
								</Button>
								<Button variant="outline" disabled={page === pageCount} onClick={() => setPage(value => value + 1)}>
									다음
								</Button>
							</div>
						</nav>
					)}
				</section>
			</div>
		</main>
	);
}
