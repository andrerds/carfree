import { useEffect } from 'react';
import { AppState } from 'react-native';

/**
 * Sem biblioteca de navegação: "foco" aqui é montar a tela e voltar
 * para o app. Suficiente para recarregar o "continue de onde parou".
 */
export function useFocusEffect(callback: () => void): void {
  useEffect(() => {
    callback();
    const sub = AppState.addEventListener('change', (estado) => {
      if (estado === 'active') callback();
    });
    return () => sub.remove();
  }, [callback]);
}
