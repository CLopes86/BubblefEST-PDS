package bolha;

import java.awt.Graphics2D;
import java.awt.Point;
import java.util.Set;

import mundo.Mundo;
import prof.jogos2D.image.ComponenteVisual;

/**
 * Representa uma bolha no jogo. Uma bolha tem uma, ou mais, cores. Uma bolha
 * pode ser rebentada ou libertada pelas ações do jogador.
 * 
 */
public interface Bolha {

	/**
	 * Indica se a bolha está fixa
	 * 
	 * @return true, se está fixa
	 */
	boolean estaFixa();

	/**
	 * rebenta a bolha
	 * 
	 * @return true se a bolha rebentou
	 */
	boolean rebentar();

	/**
	 * Indica à bolha que foi impactada por outra bolha
	 * 
	 * @param b a bolha que bateu
	 */
	void impactada(Bolha b);

	/**
	 * Indica à bolha que vai cair
	 */
	void cair();

	/**
	 * Verifica se a bolha tem uma dada cor
	 * 
	 * @param c a cor a verificar
	 * @return true se tem
	 */
	boolean temCor(Cor c);

	/**
	 * Retorna a cor da bolha (algumas bolhas podem ter outras cores, mas têm sempre
	 * uma cor "principal")
	 * 
	 * @return a cor da bolha
	 */
	public Cor getCor();

	/**
	 * Define a cor principal da bolha
	 * 
	 * @param c a cor principal da bolha
	 */
	public void setCor(Cor c);

	/**
	 * retorna todas as cores que a bolha possui
	 * 
	 * @return todas as cores que a bolha possui
	 */
	Set<Cor> getCores();

	/**
	 * Retorna o mundo onde a bolha está inserida
	 * 
	 * @return o mundo onde a bolha está inserida
	 */
	Mundo getMundo();

	/**
	 * Retorna o elemento visual que representa a bolha
	 * 
	 * @return o elemento visual que representa a bolha
	 */
	ComponenteVisual getImagem();

	/**
	 * define o elemento visual que representa a bolha
	 * 
	 * @param img o novo elemento visual
	 */
	void setImagem(ComponenteVisual img);

	/**
	 * Indica à bolha que foi colocada no mundo, numa dada posição
	 * 
	 * @param m o mundo onde colocar a bolha
	 * @param p a posição da bolha no mundo
	 */
	public void setPosicao(Mundo m, Point p);

	/**
	 * retorna a posição onde a bolha se encontra na grelha de bolhas
	 * 
	 * @return a posição onde a bolha se encontra na grelha de bolhas
	 */
	public Point getPosicaoGrelha();

	/**
	 * Desenha a bolha na sua posição
	 * 
	 * @param g onde desenhar a bolha
	 */
	void desenhar(Graphics2D g);

	/**
	 * Desenha a bolha numa dada posição
	 * 
	 * @param g onde desenhar a bolha
	 * @param x coordenada x do écran
	 * @param y coordenada y do écran
	 */
	void desenhar(Graphics2D g, float x, float y);

}