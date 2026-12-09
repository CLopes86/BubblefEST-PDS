package prof.jogos2D.image;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Point2D;

/**
 * Interface que representa todos os componentes visuais
 * 
 * @author F. Sérgio Barbosa
 */
public interface ComponenteVisual {

	/**
	 * Desenha o componente visual do jogo no ambiente gráfico g e na posição (x,y).
	 * Na sua implementação base, todos os outros métodos desenhar e
	 * desenharCentrado chamam este método, pelo que as classes que implementam esta
	 * interface apenas necessitam de implementar este método.
	 * 
	 * @param g o ambiente gráfico onde se desenha o elemento
	 * @param x coordenada x onde desenhar o elemento
	 * @param y coordenada y onde desenhar o elemento
	 */
	public void desenhar(Graphics2D g, int x, int y);

	/**
	 * Desenhar o componente visual do jogo no ambiente gráfico g e na posição p.
	 * Este é um método de conveniência que chama o método
	 * {@link #desenhar(Graphics2D, int, int)}.
	 * 
	 * @param g o ambiente gráfico onde se desenha o elemento
	 * @param p posição onde desenhar o elemento
	 */
	default public void desenhar(Graphics2D g, Point p) {
		desenhar(g, p.x, p.y);
	}

	/**
	 * desenhar o componente visual do jogo no ambiente gráfico g e na posição p
	 * Este é um método de conveniência que chama o método
	 * {@link #desenhar(Graphics2D, int, int)}.
	 * 
	 * @param g o ambiente gráfico onde se desenha o elemento
	 * @param p posição onde desenhar o elemento
	 */
	default public void desenhar(Graphics2D g, Point2D.Float p) {
		desenhar(g, (int) (p.getX() + 0.5f), (int) (p.getY() + 0.5f));
	}

	/**
	 * desenhar o componente visual do jogo no ambiente gráfico g e centrado na
	 * posição p
	 * Este é um método de conveniência que chama o método
	 * {@link #desenhar(Graphics2D, int, int)}), centrando o desenho.
	 * 
	 * @param g o ambiente gráfico onde se desenha o elemento
	 * @param p posição do centro da imagem
	 */
	default public void desenharCentrado(Graphics2D g, Point p) {
		desenhar(g, p.x - getComprimento() / 2, p.y - getAltura() / 2);
	}

	/**
	 * desenhar o componente visual do jogo no ambiente gráfico g e centrado na
	 * posição (x,y))
	 * Este é um método de conveniência que chama o método
	 * {@link #desenhar(Graphics2D, int, int)}), centrando o desenho.
	 * 
	 * @param g o ambiente gráfico onde se desenha o elemento
	 * @param x coordenada x do centro da imagem
	 * @param y coordenada y do centro da imagem
	 */
	default public void desenharCentrado(Graphics2D g, int x, int y) {
		desenhar(g, x - getComprimento() / 2, y - getAltura() / 2);
	}

	/**
	 * desenhar o componente visual do jogo no ambiente gráfico g e centrado na
	 * posição p
	 * Este é um método de conveniência que chama o método
	 * {@link #desenhar(Graphics2D, int, int)}), centrando o desenho.
	 * 
	 * @param g o ambiente gráfico onde se desenha o elemento
	 * @param p coordenada do centro da imagem
	 */
	default public void desenharCentrado(Graphics2D g, Point2D.Float p) {
		desenhar(g, (int) (p.getX() + 0.5f - getComprimento() / 2), (int) (p.getY() + 0.5f - getAltura() / 2));
	}

	/**
	 * desenhar o componente visual do jogo no ambiente gráfico g
	 * 
	 * @param g o ambiente gráfico onde se desenha o elemento
	 * 
	 * @deprecated use o desenhar o método
	 *             {@link #desenhar(Graphics2D, int, int)}),
	 */
	@Deprecated
	public void desenhar(Graphics g);

	/**
	 * indica em que posição do ecran se encontra o componente
	 * 
	 * @return a posição do ecran
	 * 
	 * @deprecated os elementos visuais não guardam a sua posição
	 */
	@Deprecated
	public Point getPosicao();

	/**
	 * indica em que posição do ecran se encontra o centro do componente
	 * 
	 * @return a posição do ecran do centro do componente
	 * 
	 * @deprecated os elementos visuais não guardam a sua posição
	 */
	@Deprecated
	public Point getPosicaoCentro();

	/**
	 * posiciona o componente na posição p do écran
	 * 
	 * @param p nova posição do componente
	 * 
	 * @deprecated use o desenhar o método
	 *             {@link #desenhar(Graphics2D, int, int)}),
	 */
	@Deprecated
	public void setPosicao(Point p);

	/**
	 * posiciona o componente centrado na posição p do écran
	 * 
	 * @deprecated os componentes não guardam a sua posição
	 * 
	 * @param p nova posição do centro do componente
	 */
	@Deprecated
	public void setPosicaoCentro(Point p);

	/**
	 * retorna o comprimento, em pixeis, do componente
	 * 
	 * @return o comprimento, em pixeis
	 */
	public int getComprimento();

	/**
	 * retorna a altura, em pixeis, do componente
	 * 
	 * @return a altura, em pixeis
	 */
	public int getAltura();

	/**
	 * retorna o retângulo que engloba o componente
	 * 
	 * @return o retângulo que engloba o componente
	 */
	@Deprecated
	public Rectangle getBounds();

	/**
	 * retorna a imagem do componente
	 * 
	 * @return a imagem do componente
	 */
	public Image getSprite();

	/**
	 * permite alterar a imagem do componente
	 * 
	 * @param sprite
	 */
	public void setSprite(Image sprite);

	/**
	 * roda o desenho
	 * 
	 * @param angulo o ângulo de rotação (em radianos) a aplicar
	 */
	public void rodar(double angulo);

	/**
	 * Coloca o desenho numa dada orientação
	 * 
	 * @param angulo o ângulo da orientação (em radianos)
	 */
	public void setAngulo(double angulo);

	/**
	 * Devolve o ângulo de que o desenho é rodado
	 * 
	 * @return o ângulo (em radianos) da imagem
	 */
	public double getAngulo();

	/**
	 * indica quantas vezes já reproduziu as animações.
	 * 
	 * @return o número de vezes que fez a animação completa
	 */
	public int numCiclosFeitos();

	/**
	 * indica se o componente é ciclico, isto é, se quando
	 * termina uma animação volta a repetir ou não
	 * 
	 * @return true, se é ciclico
	 */
	public boolean eCiclico();

	/**
	 * define se o componente volta ao início das animações quando termina
	 * 
	 * @param ciclico tipo de ciclíco a definir. true para repetir, false para
	 *                animar só uma vez
	 */
	public void setCiclico(boolean ciclico);

	/**
	 * coloca o componente em pausa, ou em movimento
	 * 
	 * @param pausa true para colocar o compoente em pausa, false para por em
	 *              movimento
	 */
	public void setPausa(boolean pausa);

	/**
	 * indica se o componente está em pausa, isto é, sem animação
	 * 
	 * @return true se está em pausa
	 */
	public boolean estaPausa();

	/**
	 * faz o reset à animação, se for um elemento animado, se não for
	 * é ignorado
	 */
	public void reset();

	/**
	 * inverte a animação, isto é, passa a animação de trás para a frente.
	 * Se não for um elemento animado ignora
	 */
	public void inverter();

	/**
	 * cria um componente visual igual a este.
	 * A cópia partilha a mesma imagem do original.
	 * 
	 * @return um clone do componente visual
	 */
	public ComponenteVisual clone();
}
