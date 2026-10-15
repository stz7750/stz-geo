import { ArrowRight, MapPin, Search } from 'lucide-react';
import { Link } from 'react-router-dom';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Card, CardContent, CardDescription, CardFooter, CardHeader } from '@/components/ui/card';
import { Separator } from '@/components/ui/separator';
import { Badge } from '@/components/ui/badge';

export default function SearchSidebar({ query, setQuery, submitted, setSubmitted, onSearch }) {
	return (
		<aside id="search-sidebar" className="flex h-full w-[280px] shrink-0 border-r sm:w-[340px]" aria-label="주소 검색">
			<Card className="h-full min-h-0 w-full gap-0 overflow-y-auto rounded-none border-0 py-0 shadow-none">
				<CardHeader className="flex flex-row items-center justify-between gap-4 px-5 py-4">
					<Link
						to="/"
						className="flex items-center gap-2.5 rounded-sm outline-none focus-visible:ring-2 focus-visible:ring-ring"
						aria-label="Atlas 홈"
					>
						<img src="https://stz-nas.myqnapcloud.com/assets/images/mainIcon.svg" alt="" className="size-7" />
						<span className="text-lg font-semibold tracking-tight">Atlas</span>
					</Link>
				</CardHeader>
				<Separator />
				<CardContent className="flex-1 px-5 pt-5 pb-0">
					<h1 className="text-sm font-semibold">주소 검색</h1>
					<CardDescription className="mt-1 text-xs">도로명 또는 지번으로 위치를 찾아보세요.</CardDescription>
					<form className="mt-4 flex gap-2" onSubmit={onSearch}>
						<div className="relative min-w-0 flex-1">
							<Search className="pointer-events-none absolute top-3 left-3 size-4 text-muted-foreground" aria-hidden="true" />
							<Input
								className="h-10 pl-9 text-sm"
								aria-label="검색할 주소"
								placeholder="주소를 입력하세요"
								value={query}
								onChange={event => {
									setQuery(event.target.value);
									setSubmitted(false);
								}}
							/>
						</div>
						<Button type="submit" size="icon-lg" disabled={!query.trim()} aria-label="주소 검색">
							<ArrowRight />
						</Button>
					</form>
					<p className="mt-2 text-[11px] text-muted-foreground">예: 세종대로 110, 역삼동 737</p>
					<div
						className="flex min-h-52 flex-col items-center justify-center gap-3 py-9 text-center max-[600px]:min-h-40"
						role="status"
						aria-live="polite"
					>
						<div className="flex size-11 items-center justify-center rounded-full bg-muted">
							<MapPin className="size-5 text-muted-foreground" strokeWidth={1.5} />
						</div>
						<div>
							<h2 className="text-sm font-medium">{submitted ? '검색 기능 준비 중' : '찾고 싶은 곳이 있나요?'}</h2>
							<p className="mt-1.5 text-xs leading-relaxed text-muted-foreground">
								{submitted ? '주소 검색은 곧 연결될 예정입니다.' : '주소를 입력하면 검색 결과가 여기에 표시됩니다.'}
							</p>
						</div>
					</div>
				</CardContent>
				<Separator />
				<CardFooter className="justify-between px-5 py-3">
					<Badge variant="secondary" className="rounded-md text-[10px] font-normal">
						일반지도
					</Badge>
					<span className="text-[11px] text-muted-foreground">VWorld</span>
				</CardFooter>
			</Card>
		</aside>
	);
}
