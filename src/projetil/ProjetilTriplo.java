package projetil;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

import prof.jogos2D.util.Vector2D;

/**
 * COMPOSITE: projétil triplo. Por fora é UM projétil (implements Projetil),
 * por dentro tem 3 projéteis iguais, disparados em leque (-15º, 0º, +15º).
 * Assim o Mundo continua a ter só um projétil e não precisa de mudar.
 *
 * Usa o PROTOTYPE (clone) para criar as cópias, por isso funciona
 * com qualquer tipo de projétil (bolha, bomba, míssil, livre).
 */
public class ProjetilTriplo implements Projetil {

	// ângulo entre os projéteis: 15 graus, convertidos para radianos
	private static final double ANGULO = Math.toRadians(15);

	// os 3 projéteis: [0] esquerda, [1] centro (o original), [2] direita
	private List<Projetil> projeteis = new ArrayList<>();

	// os que ainda se estão a mover (vão saindo quando batem)
	private List<Projetil> emVoo = new ArrayList<>();

	/**
	 * Cria o projétil triplo a partir de um projétil qualquer.
	 *
	 * @param original o projétil a triplicar (fica no centro)
	 */
	public ProjetilTriplo(Projetil original) {
		projeteis.add(original.clone());   // esquerda: uma cópia (PROTOTYPE)
		projeteis.add(original);           // centro: o original
		projeteis.add(original.clone());   // direita: outra cópia
	}

	/**
	 * Devolve uma cópia da direção rodada para o projétil i.
	 * i=0 → -15º, i=1 → 0º, i=2 → +15º
	 */
	public static Vector2D direcaoDe(int i, Vector2D dir) {
		Vector2D d = dir.clone();      // cópia: não estragar a direção original
		d.rodar((i - 1) * ANGULO);     // (0-1)=-1, (1-1)=0, (2-1)=+1
		return d;
	}

	/** Dispara os 3, cada um com a sua direção e a sua posição */
	@Override
	public void disparar(Point2D.Float pos, Vector2D dir) {
		for (int i = 0; i < projeteis.size(); i++) {
			// cada um tem de ter um ponto NOVO: o mover() altera a posição
			Point2D.Float posI = new Point2D.Float(pos.x, pos.y);
			projeteis.get(i).disparar(posI, direcaoDe(i, dir));
		}
		// agora estão os 3 em voo
		emVoo = new ArrayList<>(projeteis);
	}

	/**
	 * Move os que estão em voo. Os que batem saem da lista.
	 *
	 * @return true enquanto houver algum ainda a mover-se
	 */
	@Override
	public boolean mover() {
		// move cada um; se o mover() devolver false (bateu), sai da lista
		emVoo.removeIf(p -> !p.mover());
		return !emVoo.isEmpty();
	}

	/** Desenha os que estão em voo */
	@Override
	public void desenhar(Graphics2D g) {
		for (Projetil p : emVoo)
			p.desenhar(g);
	}

	/** No lançador, basta desenhar o do centro */
	@Override
	public void desenhar(Graphics2D g, float x, float y) {
		projeteis.get(1).desenhar(g, x, y);
	}

	/** Desenha as 3 miras, em leque */
	@Override
	public void desenharMira(Graphics2D g, Point p, Vector2D dir) {
		for (int i = 0; i < projeteis.size(); i++)
			projeteis.get(i).desenharMira(g, p, direcaoDe(i, dir));
	}

	/** É válido se o do centro (o original) for válido */
	@Override
	public boolean eValido() {
		return projeteis.get(1).eValido();
	}

	/** PROTOTYPE: um triplo novo, a partir de uma cópia do original */
	@Override
	public ProjetilTriplo clone() {
		return new ProjetilTriplo(projeteis.get(1).clone());
	}
}