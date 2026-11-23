import bookSpinner from '../../assets/mainIcon-book-10s-spinner.gif';
import { useSpinnerStore } from '@/store/common/useSpinnerStore.js';

const HIDE_TIME = 0.1;
const SHOW_TIME = 0.1;

export default function Spinner({ size = 64, label = '로딩 중' }) {
	const isVisible = useSpinnerStore(state => state.activeCount > 0);

	if (!isVisible) return null;

	return (
		<div
			role="status"
			className="fixed inset-0 z-[9999] flex items-center justify-center bg-black/50"
			style={{
				width: '100%',
				height: '100%',
				top: '0px',
				transition: `opacity ${SHOW_TIME + HIDE_TIME}s, visibility ${SHOW_TIME}s`,
			}}
		>
			<img src={bookSpinner} alt="" width={size} height={size} />
			<span className="sr-only">{label}</span>
		</div>
	);
}
