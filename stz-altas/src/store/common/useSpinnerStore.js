/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : useSpinnerStore.js
 * 📁 PACKAGE  : stz-geo-
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 11. 23.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 *   -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 *   - DATE : 2026/11/23 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
import { create } from 'zustand';

export const useSpinnerStore = create(set => ({
	activeCount: 0,

	start: () => set(state => ({ activeCount: state.activeCount + 1 })),

	stop: () => set(state => ({ activeCount: Math.max(0, state.activeCount - 1) })),
}));
