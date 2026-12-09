package projetil;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import bolha.Bolha;
import mundo.Grelha;
import mundo.Mundo;
import prof.jogos2D.efeito.EfeitoComParticulas;
import prof.jogos2D.image.ComponenteVisual;
import prof.jogos2D.particula.GeradorParticulas;
import prof.jogos2D.particula.MotorParticulas;
import prof.jogos2D.particula.Particula;
import prof.jogos2D.util.Vector2D;

/**
 * Representa u projétil bomba, isto é, um projétil que rebenta com as bolas num
 * raio de explosão (raio de 2)
 */
public class ProjetilBomba implements Projetil {

	private ComponenteVisual imagem;
	private Point2D.Float posicao;
	private Mundo mundo;
	private Vector2D direcao;
	private double velocidade;
	private boolean ativa = true;
	private float imprimirAt = 2f;
	private int raio;

	/**
	 * Cria o projétil bomba
	 * 
	 * @param imagem     imagem do projétil
	 * @param posicao    posição inicial
	 * @param velocidade velocidade de movimento
	 * @param m          mundo onde se deslocará
	 */
	public ProjetilBomba(ComponenteVisual imagem, Point2D.Float posicao, double velocidade, Mundo m) {
		this.imagem = imagem;
		this.posicao = posicao;
		this.mundo = m;
		this.velocidade = velocidade;
		raio = (int) (mundo.getGrelha().getRaio() * 0.5f);
	}

	@Override
	public boolean mover() {
		if (direcao == null)
			throw new IllegalStateException("Não tem direçao atribuida, já foi disparado?");
		Grelha grelha = mundo.getGrelha();
		int passos = 4; // sub-passos para não atravessar bolas
		for (int i = 0; i < passos; i++) {
			posicao.x += velocidade * direcao.x / passos;
			posicao.y += velocidade * direcao.y / passos;
			if (posicao.x < raio) {
				posicao.x = raio;
				direcao.x = -direcao.x;
			} else if (posicao.x > grelha.largura() - raio) {
				posicao.x = grelha.largura() - raio;
				direcao.x = -direcao.x;
			}
			if (posicao.y <= raio || grelha.colide(posicao.x, posicao.y)) {
				ativarEm(posicao);
				return false;
			}
		}
		return true;
	}

	@Override
	public void desenhar(Graphics2D g) {
		imagem.desenharCentrado(g, posicao);
	}

	@Override
	public void desenhar(Graphics2D g, float x, float y) {
		imagem.desenharCentrado(g, (int) x, (int) y);
	}

	@Override
	public void desenharMira(Graphics2D g, Point p, Vector2D dir) {
		Grelha grelha = mundo.getGrelha();
		double x = p.x, y = p.y, vx = dir.x * 6, vy = dir.y * 6;
		g.setColor(Color.LIGHT_GRAY);

		boolean last = false;
		for (int i = 0; i < 500; i++) {
			x += vx;
			y += vy;
			if (x < raio) {
				x = raio;
				vx = -vx;
			} else if (x > grelha.largura() - raio) {
				x = grelha.largura() - raio;
				vx = -vx;
			}
			if (!last && (y <= raio || grelha.colide(x, y))) {
				last = true;
				i = 500 - 3;
			}
			// só desenhar de algum em algum espaço, espaço esse que vai variando
			// para dar um efeito de movimento
			if (i % 3 == Math.round(imprimirAt))
				g.fillOval((int) x - 2, (int) y - 2, 5, 5);
		}
		imprimirAt += 0.16;
		if (imprimirAt > 2)
			imprimirAt = 0;
	}

	@Override
	public void disparar(Point2D.Float pos, Vector2D dir) {
		posicao = pos;
		direcao = dir.clone();
		direcao.normalizar();
	}

	/**
	 * Ativa o projétil, isto é, o projétil colidiu com alguma coisa e é preciso
	 * ativá-lo. Como cada projétil se ativa de maneira diferente, podia-se usar
	 * este método como uma versão minimalista da pattern Template Method entre este
	 * e o projétil bolha (nao é para fazer isto)
	 * 
	 * @param pos onde foi a colisão
	 */
	protected void ativarEm(Point2D.Float pos) {
		if (!ativa)
			return;
		Grelha g = mundo.getGrelha();
		Point p = g.celulaLivre(pos.x, pos.y);

		List<Bolha> vizinhos1 = g.bolhasVizinhas(p);
		Set<Bolha> vizinhos2 = new HashSet<>(vizinhos1);
		for (Bolha b : vizinhos1)
			vizinhos2.addAll(g.bolhasVizinhas(b.getPosicaoGrelha()));
		// vizinhos2.remove(this);
		for (Bolha b : vizinhos2)
			b.rebentar();
		int r = g.getRaio();
		Particula ps[] = GeradorParticulas.imagemExplodir((BufferedImage) imagem.getSprite(),
				(int) pos.x - r, (int) pos.y - r, 0.5f, 0.5f, 3.0f, 15);
		MotorParticulas particulas = new MotorParticulas(ps, 0.2f, 9);
		particulas.atualizar();
		EfeitoComParticulas fx = new EfeitoComParticulas(particulas);
		mundo.addFx(fx);
		ativa = false;
	}

	@Override
	public boolean eValido() {
		return true;
	}

}
