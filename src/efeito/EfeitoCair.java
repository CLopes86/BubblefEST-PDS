package efeito;

import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.geom.Point2D.Float;
import java.util.concurrent.ThreadLocalRandom;

import bolha.Bolha;
import prof.jogos2D.efeito.EfeitoBase;
import prof.jogos2D.util.Vector2D;

/**
 * Um efeito exclusivo deste jogo, que faz com que a bolha, ao cair, primeiro dê
 * um pequeno salto e depois é que cai
 */
public class EfeitoCair extends EfeitoBase {

	private Point2D.Float posicao, posicaoInical;
	private Vector2D direcao, direcaoInicial;
	private int fundo;
	private Bolha bola;

	/**
	 * Cria o efeito de cair
	 * 
	 * @param b       a bolha a cair
	 * @param posicao a posição inicial da bolha
	 * @param fundo   a posiçao do fundo, isto é, onde se considera que a bolha
	 *                desaparece
	 */
	public EfeitoCair(Bolha b, Float posicao, int fundo) {
		this.bola = b;
		this.posicao = posicao;
		this.posicaoInical = (Point2D.Float) posicao.clone();
		direcao = new Vector2D(ThreadLocalRandom.current().nextDouble(2),
				-6 - ThreadLocalRandom.current().nextDouble(2));
		direcaoInicial = direcao.clone();
		this.fundo = fundo;
	}

	@Override
	public void desenhar(Graphics2D g) {
		bola.desenhar(g, posicao.x, posicao.y);
	}

	@Override
	public void atualizar() {
		posicao.x += direcao.x;
		posicao.y += direcao.y;
		direcao.y += 0.5;
	}

	@Override
	public void reset() {
		direcao = direcaoInicial.clone();
		posicao = (Point2D.Float) posicaoInical.clone();
	}

	@Override
	protected boolean estaTerminado() {
		return posicao.y > fundo;
	}
}
