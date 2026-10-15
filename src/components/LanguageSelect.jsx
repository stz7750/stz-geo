import { useTranslation } from 'react-i18next';

export default function LanguageSelect() {
	const { t, i18n } = useTranslation();
	return (
		<select
			aria-label={t('language.label')}
			value={i18n.resolvedLanguage}
			onChange={event => i18n.changeLanguage(event.target.value)}
			className="h-9 rounded-md border border-input bg-background px-2 text-xs text-foreground outline-none focus-visible:ring-2 focus-visible:ring-ring"
		>
			<option value="ko" lang="ko">
				한국어
			</option>
			<option value="ja" lang="ja">
				日本語
			</option>
			<option value="en" lang="en">
				English
			</option>
		</select>
	);
}
