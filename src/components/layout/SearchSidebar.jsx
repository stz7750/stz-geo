import { addressCoordinates } from '@/utils/addressCoordinates';
import { useTranslation } from 'react-i18next';
import { ArrowRight, MapPin, Search, LoaderCircle } from 'lucide-react';
import { Link } from 'react-router-dom';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Card, CardContent, CardDescription, CardFooter, CardHeader } from '@/components/ui/card';
import { Separator } from '@/components/ui/separator';
import { Badge } from '@/components/ui/badge';

export default function SearchSidebar({ query, setQuery, results, status, page, search, selected, onSelect, onSearch }) {
	const { t } = useTranslation();
	return (
		<aside id="search-sidebar" className="flex h-full w-[280px] shrink-0 border-r sm:w-[340px]" aria-label={t('search.title')}>
			<Card className="h-full min-h-0 w-full gap-0 overflow-y-auto rounded-none border-0 py-0 shadow-none">
				<CardHeader className="flex flex-row items-center justify-between gap-4 px-5 py-4">
					<Link
						to="/"
						className="flex items-center gap-2.5 rounded-sm outline-none focus-visible:ring-2 focus-visible:ring-ring"
						aria-label={t('app.home')}
					>
						<img src="https://stz-nas.myqnapcloud.com/assets/images/mainIcon.svg" alt="" className="size-7" />
						<span className="text-lg font-semibold tracking-tight">{t('app.name')}</span>
					</Link>
				</CardHeader>
				<Separator />
				<CardContent className="flex-1 px-5 pt-5 pb-0">
					<h1 className="text-sm font-semibold">{t('search.title')}</h1>
					<CardDescription className="mt-1 text-xs">{t('search.description')}</CardDescription>
					<form className="mt-4 flex gap-2" onSubmit={onSearch}>
						<div className="relative min-w-0 flex-1">
							<Search className="pointer-events-none absolute top-3 left-3 size-4 text-muted-foreground" aria-hidden="true" />
							<Input
								className="h-10 pl-9 text-sm"
								aria-label={t('search.inputLabel')}
								placeholder={t('search.placeholder')}
								value={query}
								onChange={event => setQuery(event.target.value)}
							/>
						</div>
						<Button type="submit" size="icon-lg" disabled={!query.trim() || status === 'loading'} aria-label={t('search.title')}>
							{status === 'loading' ? <LoaderCircle className="animate-spin motion-reduce:animate-none" /> : <ArrowRight />}
						</Button>
					</form>
					<p className="mt-2 text-[11px] text-muted-foreground">{t('search.example')}</p>
					<div className="mt-5" aria-busy={status === 'loading'}>
						<p className="text-xs text-muted-foreground" role={status === 'error' ? 'alert' : 'status'} aria-live="polite">
							{status === 'loading'
								? t('search.loading')
								: status === 'error'
									? t('search.error')
									: status === 'success'
										? t('search.resultCount', { count: results.length })
										: ''}
						</p>
						{results.length > 0 ? (
							<ul className="mt-3 space-y-2 pb-4">
								{results.map((address, index) => (
									<li key={address.addressId ?? index}>
										<button
											type="button"
											disabled={!addressCoordinates(address)}
											aria-pressed={selected === address}
											onClick={() => onSelect(address)}
											className={`w-full rounded-lg border p-3 text-left transition-colors hover:bg-accent focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring disabled:cursor-default disabled:opacity-60 ${selected === address ? 'border-primary bg-accent' : 'border-border'}`}
										>
											<span className="block text-sm font-medium leading-relaxed">{address.roadAddr}</span>
											{address.buildingNm && <span className="mt-1 block text-xs">{address.buildingNm}</span>}
											{address.jibun && <span className="mt-1 block text-xs text-muted-foreground">{address.jibun}</span>}
											{address.postalCode && (
												<span className="mt-1 block text-xs text-muted-foreground">
													{t('search.postalCode')}: {address.postalCode}
												</span>
											)}
											{!addressCoordinates(address) && (
												<span className="mt-1 block text-xs text-muted-foreground">{t('search.noCoordinates')}</span>
											)}
										</button>
									</li>
								))}
							</ul>
						) : (
							status !== 'loading' &&
							status !== 'error' && (
								<div className="flex min-h-52 flex-col items-center justify-center gap-3 py-9 text-center">
									<div className="flex size-11 items-center justify-center rounded-full bg-muted">
										<MapPin className="size-5 text-muted-foreground" strokeWidth={1.5} />
									</div>
									<h2 className="text-sm font-medium">{t(status === 'success' ? 'search.noResults' : 'search.emptyTitle')}</h2>
									<p className="text-xs leading-relaxed text-muted-foreground">
										{t(status === 'success' ? 'search.tryAnother' : 'search.emptyDescription')}
									</p>
								</div>
							)
						)}
						{status === 'success' && (page > 1 || results.length === 20) && (
							<nav className="flex items-center justify-between gap-2 py-3" aria-label={t('search.pagination')}>
								<Button variant="outline" size="sm" disabled={page === 1} onClick={() => search(page - 1)}>
									{t('search.previous')}
								</Button>
								<span className="text-xs text-muted-foreground">{t('search.page', { page })}</span>
								<Button variant="outline" size="sm" disabled={results.length < 20} onClick={() => search(page + 1)}>
									{t('search.next')}
								</Button>
							</nav>
						)}
					</div>
				</CardContent>
				<Separator />
				<CardFooter className="justify-between px-5 py-3">
					<Badge variant="secondary" className="rounded-md text-[10px] font-normal">
						{t('map.standard')}
					</Badge>
					<span className="text-[11px] text-muted-foreground">VWorld</span>
				</CardFooter>
			</Card>
		</aside>
	);
}
