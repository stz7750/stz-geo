import AddressResults from '@/components/AddressResults';
import { useTranslation } from 'react-i18next';
import { ArrowRight, Search, LoaderCircle } from 'lucide-react';
import { Link } from 'react-router-dom';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Card, CardContent, CardDescription, CardFooter, CardHeader } from '@/components/ui/card';
import { Separator } from '@/components/ui/separator';
import { Badge } from '@/components/ui/badge';

export default function SearchSidebar({ query, setQuery, results, status, page, search, selected, onSelect, onSearch }) {
	const { t } = useTranslation();
	return (
		<aside id="search-sidebar" className="hidden h-full w-[340px] shrink-0 border-r md:flex" aria-label={t('search.title')}>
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
					<div className="mt-5">
						<AddressResults results={results} status={status} page={page} search={search} selected={selected} onSelect={onSelect} />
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
