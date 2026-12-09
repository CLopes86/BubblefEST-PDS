package prof.jogos2D.util;

import java.awt.Component;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

/**
 * Classe que permite saber qual o estado do rato a cada momento.
 * 
 * @author F. Sérgio Barbosa
 */
public class MouseInput {

	private boolean premidos[];
	private MouseEvent ultimoEvento;

	/**
	 * Cria um MouseInput que analisa o estado do rato sobre a zona pretendida
	 * 
	 * @param area a zona pretendida
	 */
	public MouseInput(Component area) {
		premidos = new boolean[MouseInfo.getNumberOfButtons() + 1];
		for (int i = 0; i < premidos.length; i++)
			premidos[i] = false;
		MouseListening list = new MouseListening();
		area.addMouseListener(list);
		area.addMouseMotionListener(list);
		ultimoEvento = new MouseEvent(area, 0, System.currentTimeMillis(), 0, 0, 0, 0, false);
	}

	/**
	 * Indica se um botão está premido
	 * 
	 * @param botao o número do botão a ver se está premido
	 * @return true se o botão está premido
	 */
	public boolean botaoEstaPremido(int botao) {
		return premidos[botao];
	}

	/**
	 * Limpa o estado de premido do botão, obrigando assim o botão a ser libertado
	 * e voltado a premir para ser considerado novamente como premido
	 * 
	 * @param botao o número do botão a desconsiderar
	 */
	public void limpaBotao(int botao) {
		premidos[botao] = false;
	}

	/**
	 * Retorna a posição atual do rato, conforme dada pelo último evento recebido na
	 * zona monitorizada.
	 * 
	 * @return a posição do rato.
	 */
	public Point getPosicaoAtual() {
		return ultimoEvento.getPoint();
	}

	/**
	 * Retorna o último evento relativo ao rato registado
	 * 
	 * @return o último evento relativo ao rato registado
	 */
	public MouseEvent ultimoEvento() {
		return ultimoEvento;
	}

	private class MouseListening implements MouseListener, MouseMotionListener {

		private void atualizarInfo(MouseEvent e) {
			ultimoEvento = e;
		}

		@Override
		public void mouseDragged(MouseEvent e) {
			atualizarInfo(e);
		}

		@Override
		public void mouseMoved(MouseEvent e) {
			atualizarInfo(e);
		}

		@Override
		public void mouseClicked(MouseEvent e) {
		}

		@Override
		public void mousePressed(MouseEvent e) {
			atualizarInfo(e);
			premidos[e.getButton()] = true;
		}

		@Override
		public void mouseReleased(MouseEvent e) {
			atualizarInfo(e);
			premidos[e.getButton()] = false;
		}

		@Override
		public void mouseEntered(MouseEvent e) {
			atualizarInfo(e);
		}

		@Override
		public void mouseExited(MouseEvent e) {
			atualizarInfo(e);
		}
	}
}
