package mundo;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;

import prof.jogos2D.util.Vector2D;
import projetil.Projetil;
import projetil.ProjetilTriplo;

/**
 * Classe que representa o lançador de projéteis.
 */
public class Lancador {
	// constantes para o desenho do lançador
	private static final Color COR_BORDA = new Color(160, 170, 200);
	private static final GradientPaint FUNDO_PAINT = new GradientPaint(0, 0, new Color(20, 40, 80), 0, -90,
			new Color(100, 190, 255));
	private static final int xs[] = { 0, -6, -15, 0, 15, 6 };
	private static final int ys[] = { 0, -70, -70, -90, -70, -70 };

	// constantes do comportamento do lançador
	private static final double ANGULO_MIN = Math.toRadians(190); // inclinação mínima
	private static final double ANGULO_MAX = Math.toRadians(350); // inclinação máxima

	private Mundo mundo;
	private Point posicao;
	private Projetil projetilAtual;
	private Vector2D direcao;
	private boolean triplo = false;

	/**
	 * Cria um lançador
	 * 
	 * @param mundo   mundo onde o lançador está colocado e para onde enviará os
	 *                projéteis
	 * @param direcao direção inicial para onde aponta
	 */
	public Lancador(Mundo mundo, Vector2D direcao) {
		this.mundo = mundo;
		this.direcao = direcao.clone();
	}

	/**
	 * Roda o lançador de um dado ângulo
	 * 
	 * @param angulo ângulo a rodar
	 */
	public void rodar(double angulo) {
		if (angulo < 0 && direcao.getAngulo() > ANGULO_MIN
				|| angulo > 0 && direcao.getAngulo() < ANGULO_MAX)
			direcao.rodar(angulo);
	}

	/**
	 * Define o projétil a ser lançado
	 * 
	 * @param p o projétil a ser lançado
	 */
	public void setProjetil(Projetil p) {
		projetilAtual = p;
	}
	
	public void ativarTriplo() {
		triplo = true;
		System.out.println("Triplo ativado");
	}

	/** Retorna o projétil atualmente pronto a ser lançado */
	public Projetil getProjetilAtual() {
		return projetilAtual;
	}

	/**
	 * desenha o lançador
	 * 
	 * @param g onde desenhar
	 */
	public void desenhar(Graphics2D g) {
		AffineTransform oldT = g.getTransform();
		g.translate(posicao.x, posicao.y);
		g.rotate(Math.PI / 2 + direcao.getAngulo());

		g.setPaint(FUNDO_PAINT);
		g.fillPolygon(xs, ys, xs.length);
		g.setColor(COR_BORDA);
		g.drawPolygon(xs, ys, xs.length);
		g.setTransform(oldT);

		if (projetilAtual != null) {
			projetilAtual.desenhar(g, posicao.x, posicao.y);
			if (triplo) {
				// triplo armado: mostra as 3 miras em leque (-15º, 0º, +15º)
				for (int i = 0; i < 3; i++)
					projetilAtual.desenharMira(g, posicao, ProjetilTriplo.direcaoDe(i, direcao));
			} else {
				projetilAtual.desenharMira(g, posicao, direcao);
			}
		}
	}

	/** dispara o projétil atual (triplicado, se o triplo estiver ativo) */
	public void disparar() {
		Projetil p = projetilAtual;
		if (triplo) {
			// COMPOSITE: embrulha o projétil atual em 3 (usa o clone, PROTOTYPE)
			p = new ProjetilTriplo(projetilAtual);
			triplo = false;   // só vale para um disparo
		}
		p.disparar(new Point2D.Float(posicao.x, posicao.y), direcao);
		mundo.addProjetil(p);
	}

	/**
	 * define o ângulo (em radianos) de lançamento
	 * 
	 * @param angulo o ângulo final
	 */
	public void setAngulo(double angulo) {
		if (angulo < ANGULO_MIN)
			angulo = ANGULO_MIN;
		if (angulo > ANGULO_MAX)
			angulo = ANGULO_MAX;
		direcao.setAngulo(angulo);
	}

	/**
	 * Define a direção de lançamento
	 * 
	 * @param dir a nova direção de lançamento
	 */
	public void setDirecao(Vector2D dir) {
		setAngulo(dir.getAngulo());
	}

	/** retorna o ângulo de lançamento */
	public double getAngulo() {
		return direcao.getAngulo();
	}

	/**
	 * Define a posição do centro do lançador
	 * 
	 * @param p a noa posição
	 */
	public void setPosicao(Point p) {
		this.posicao = p;
	}

	/** retorna a posição do centro do lançador */
	public Point getPosicao() {
		return posicao;
	}
}
