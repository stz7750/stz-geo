import { useTranslation } from 'react-i18next';
import { Button } from '@/components/ui/button';

export default function ThemeSwitch({ theme, setTheme }) {
	const { t } = useTranslation();
	return (
		<div role="group" aria-label={t('theme.label')} className="theme-switch" data-theme={theme}>
			<span className="theme-switch-indicator" aria-hidden="true" />
			<Button
				type="button"
				variant="ghost"
				size="sm"
				aria-pressed={theme === 'dark'}
				onClick={() => setTheme('dark')}
				className="theme-option theme-option-dark"
			>
				{t('theme.dark')}
			</Button>
			<Button
				type="button"
				variant="ghost"
				size="sm"
				aria-pressed={theme === 'light'}
				onClick={() => setTheme('light')}
				className="theme-option theme-option-light"
			>
				{t('theme.light')}
			</Button>
		</div>
	);
}
