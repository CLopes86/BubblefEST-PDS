package projetil;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Point2D.Float;
import java.util.HashSet;

import bolha.Bolha;
import mundo.Grelha;
import mundo.Mundo;
import prof.jogos2D.image.ComponenteVisual;
import prof.jogos2D.util.Vector2D;

/**
 * Representa um projétil Missil, isto é, um projétil que se move em linha reta
 * rebentando todas as bolhas no seu caminho.
 */
public class ProjetilMissil implements Projetil, Cloneable {
	private ComponenteVisual imagem;
	private Point2D.Float posicao;
	private Mundo mundo;
	private Vector2D direcao;
	private double velocidade;
	private float imprimirAt = 2f;
	private HashSet<Bolha> atingidas = new HashSet<>();

	/**
	 * Cria o missil
	 * 
	 * @param imagem     imagem do projétil
	 * @param posicao    posição inicial
	 * @param velocidade velocidade inicial
	 * @param mundo      mundo onde se irá movimentar
	 */
	public ProjetilMissil(ComponenteVisual imagem, Point2D.Float posicao, double velocidade, Mundo mundo) {
		this.imagem = imagem;
		this.mundo = mundo;
		this.velocidade = velocidade;
		this.posicao = posicao;
	}

	@Override
	public void disparar(Float pos, Vector2D dir) {
		posicao = pos;
		direcao = dir.clone();
		direcao.normalizar();
	}

	@Override
	public boolean mover() {
		if (direcao == null)
			throw new IllegalStateException("Não tem direçao atribuida, já foi disparado?");
		Grelha grelha = mundo.getGrelha();
		int raio = grelha.getRaio();
		int passos = 4; // sub-passos para não atravessar bolas
		for (int i = 0; i < passos; i++) {
			posicao.x += velocidade * direcao.x / passos;
			posicao.y += velocidade * direcao.y / passos;
			if (posicao.x < raio)
				return false;
			if (posicao.x > grelha.largura())
				return false;
			if (posicao.y < 0)
				return false;
			Bolha b = grelha.getBolhaAt(posicao);
			if (b != null && !atingidas.contains(b)) {
				b.rebentar();
				atingidas.add(b);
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
		imagem.setAngulo(dir.getAngulo());

		Grelha grelha = mundo.getGrelha();
		double x = p.x, y = p.y, vx = dir.x * 6, vy = dir.y * 6;
		g.setColor(Color.ORANGE);

		for (int i = 0; i < 500; i++) {
			x += vx;
			y += vy;
			if (x < 0)
				break;
			if (x > grelha.largura())
				break;
			if (y < 0)
				break;
			// só desenhar de algum em algum espaço, espaço esse que vai variando
			// para dar um efeito de movimento
			if (i % 3 == Math.round(imprimirAt))
				g.fillOval((int) x - 2, (int) y - 2, 5, 5);
		}
		imprimirAt += 0.16f;
		if (imprimirAt > 2)
			imprimirAt = 0;
	}

	@Override
	public boolean eValido() {
		return true;
	}
	
	/**
	 * PROTOTYPE: copia o míssil, ainda por disparar.
	 * Cópias profundas: a imagem e o conjunto de bolhas atingidas
	 * (cada míssil tem de ter os seus).
	 */
	@Override
	public ProjetilMissil clone() {
		try {
			ProjetilMissil copia = (ProjetilMissil) super.clone();   // cópia rasa
			copia.imagem = imagem.clone();                // imagem própria
			copia.atingidas = new HashSet<>();            // começa sem bolhas atingidas
			return copia;
		} catch (CloneNotSupportedException e) {
			// nunca acontece, porque a classe implementa Cloneable
			throw new IllegalStateException("Não foi possível clonar o míssil", e);
		}
	}
}
