import { useTranslation } from 'react-i18next';
import { MapPin } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { addressCoordinates } from '@/utils/addressCoordinates';

export default function AddressResults({ results, status, page, search, selected, onSelect }) {
	const { t } = useTranslation();
	return (
		<div className="min-w-0" aria-busy={status === 'loading'}>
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
	);
}
