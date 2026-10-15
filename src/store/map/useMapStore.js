import { create } from 'zustand';

export const useMapStore = create(set => ({
	map: null,
	setMap: map => set({ map }),
}));
