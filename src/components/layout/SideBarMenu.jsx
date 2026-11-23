import { Dialog } from 'radix-ui';
import { useState } from 'react';
import { FaBars, FaTimes } from 'react-icons/fa';
import SideBar from '@/components/common/SideBar';
import { Button } from '@/components/ui/button';
import { cn } from '@/utils/cn';
import './SideBarMenu.css';

const menuItems = [
	{ menuId: 'atlas', menuName: 'Atlas' },
	{ menuId: 'map', parentMenuId: 'atlas', menuName: '지도', menuPath: '', iconNm: 'MAP' },
	{ menuId: 'batch', parentMenuId: 'atlas', menuName: '배치 이력', menuPath: 'batch-history', iconNm: 'HISTORY' },
];

const buttonClass =
	'size-14 rounded-2xl border bg-card text-card-foreground shadow-sm hover:bg-accent hover:text-accent-foreground md:size-10 md:rounded-xl md:shadow-none';
const activeButtonClass = 'border-emerald-400 bg-emerald-400 text-emerald-950 hover:bg-emerald-300 hover:text-emerald-950';

export default function SideBarMenu({ theme, setTheme }) {
	const [open, setOpen] = useState(false);

	function setIsDarkMode(update) {
		setTheme(current => (update(current === 'dark') ? 'dark' : 'light'));
	}

	return (
		<Dialog.Root modal={false} open={open} onOpenChange={setOpen}>
			<Dialog.Trigger asChild>
				<Button
					type="button"
					size="icon-lg"
					className={cn(buttonClass, open && activeButtonClass)}
					aria-label={open ? '메뉴 닫기' : '메뉴 열기'}
				>
					{open ? <FaTimes className="size-5" aria-hidden="true" /> : <FaBars className="size-5" aria-hidden="true" />}
				</Button>
			</Dialog.Trigger>
			<Dialog.Portal>
				<Dialog.Content
					aria-describedby={undefined}
					className="atlas-sidebar-drawer fixed top-[calc(max(16px,env(safe-area-inset-top))+64px)] bottom-[max(12px,env(safe-area-inset-bottom))] left-4 z-50 w-72 max-w-[calc(100%-1.5rem)] text-foreground motion-safe:animate-in motion-safe:slide-in-from-left md:top-[97px] md:left-8"
				>
					<Dialog.Title className="sr-only">메뉴</Dialog.Title>
					<nav
						aria-label="Atlas 메뉴"
						className="h-full"
						onClick={event => {
							if (event.target.closest('a')) setOpen(false);
						}}
					>
						<SideBar data={menuItems} isDarkMode={theme === 'dark'} setIsDarkMode={setIsDarkMode} />
					</nav>
				</Dialog.Content>
			</Dialog.Portal>
		</Dialog.Root>
	);
}
