package projetil;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;

import prof.jogos2D.util.Vector2D;

/**
 * Representa um projétil que é atirado pelo lançador. Além do seu movimento, o
 * projétil também é responsável por desenhar o seu trajeto para ajudar o
 * jogador a apontar o lançador.
 * 
 */
public interface Projetil {

	/**
	 * Dispara o projétil desde uma posição e segundo uma dada direção
	 * 
	 * @param pos posição do disparo
	 * @param dir direção do movimento inicial
	 */
	void disparar(Point2D.Float pos, Vector2D dir);

	/**
	 * Move o projétil até este atingir o alvo
	 * 
	 * @return true, se o projétil se moveu, false se ficou inativo
	 */
	boolean mover();

	/**
	 * Desenha o projétil num ambiente gráfico
	 * 
	 * @param g onde desenhar o projétil
	 */
	void desenhar(Graphics2D g);

	/**
	 * Desenha o projétil numa dada posição
	 * 
	 * @param g onde desenhar
	 * @param x a posição x do centro do desenho
	 * @param y a posição y do centro do desenho
	 */
	void desenhar(Graphics2D g, float x, float y);

	/**
	 * Desenha a mira, ou o trajeto, que o projétil faria se fosse disparado numa
	 * dada posição e numa dada direção
	 * 
	 * @param g   onde desenhar
	 * @param p   a posição de partida
	 * @param dir a direção inicial
	 */
	void desenharMira(Graphics2D g, Point p, Vector2D dir);

	/**
	 * Indica se o projétil ainda é válido.
	 * 
	 * @return true, se for válido
	 */
	boolean eValido();
	
	/**
	 * PROTOTYPE: cria uma cópia deste projétil, ainda por disparar.
	 * Permite copiar qualquer projétil sem saber a sua classe.
	 *
	 * @return a cópia
	 */
	Projetil clone();

}
