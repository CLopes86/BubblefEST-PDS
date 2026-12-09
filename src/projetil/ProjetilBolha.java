package projetil;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.List;
import java.util.Set;

import bolha.Bolha;
import mundo.Grelha;
import mundo.Mundo;
import prof.jogos2D.util.Vector2D;

/**
 * Projétil que quando chega ao destino coloca uma bolha na grelha.
 */
public class ProjetilBolha implements Projetil {

	private Bolha bolha;
	private Point2D.Float posicao;
	private Mundo mundo;
	private Vector2D direcao;
	private double velocidade;
	private boolean ativa = true;
	private float imprimirAt = 2f;
	private int raio;

	/**
	 * Cria um projétil bolha
	 * 
	 * @param b          a bolha a colocar na grelha no impacto
	 * @param posicao    a posição inicial do disparo
	 * @param velocidade a velocidade do projétil
	 * @param m          o mundo onde o projétil se moverá
	 */
	public ProjetilBolha(Bolha b, Point2D.Float posicao, double velocidade, Mundo m) {
		bolha = b;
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
		int passos = 4; // sub-passos para não atravessar bolhas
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
		bolha.desenhar(g, posicao.x, posicao.y);
	}

	@Override
	public void desenhar(Graphics2D g, float x, float y) {
		bolha.desenhar(g, x, y);
	}

	@Override
	public void desenharMira(Graphics2D g, Point p, Vector2D dir) {
		if (bolha == null)
			return;
		Grelha grelha = mundo.getGrelha();

		double x = p.x, y = p.y, vx = dir.x * 6, vy = dir.y * 6;
		g.setColor(bolha.getCor().getColor());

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
	 * e o projétil bomba (nao é para fazer isto)
	 * 
	 * @param pos onde foi a colisão
	 */
	protected void ativarEm(Point2D.Float pos) {
		if (!ativa)
			return;

		// ver qual a célula livre mais perto deste local e colocar lá a bolha
		Grelha grelha = mundo.getGrelha();
		Point p = grelha.celulaLivre(pos.x, pos.y);
		mundo.addBolha(p.y, p.x, bolha);

		List<Bolha> impactadas = grelha.bolhasVizinhas(p);
		// ver quais as bolhas que foram agrupadas por esta bolha
		Set<Bolha> alvos = grelha.bolhasAgrupadas(p, b -> b.temCor(bolha.getCor()));
		impactadas.removeAll(alvos);
		if (alvos.size() >= 3)
			alvos.forEach(b -> b.rebentar());

		// ver quais as bolas que foram impactadas por este projétil e assim ativá-las,
		// se estas forem ativáveis
		impactadas.forEach(b -> b.impactada(bolha));

		ativa = false;
	}

	@Override
	public boolean eValido() {
		return mundo.getGrelha().coresPresentes().contains(bolha.getCor());
	}

}
