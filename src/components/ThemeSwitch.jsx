import { Button } from '@/components/ui/button';

export default function ThemeSwitch({ theme, setTheme }) {
	return (
		<div role="group" aria-label="테마 선택" className="theme-switch" data-theme={theme}>
			<span className="theme-switch-indicator" aria-hidden="true" />
			<Button
				type="button"
				variant="ghost"
				size="sm"
				aria-pressed={theme === 'dark'}
				onClick={() => setTheme('dark')}
				className="theme-option theme-option-dark"
			>
				Dark
			</Button>
			<Button
				type="button"
				variant="ghost"
				size="sm"
				aria-pressed={theme === 'light'}
				onClick={() => setTheme('light')}
				className="theme-option theme-option-light"
			>
				White
			</Button>
		</div>
	);
}
