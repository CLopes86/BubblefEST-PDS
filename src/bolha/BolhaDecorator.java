package bolha;

import java.awt.Graphics2D;
import java.awt.Point;
import java.util.Set;

import mundo.Mundo;
import prof.jogos2D.image.ComponenteVisual;

/**
 * DECORATOR das bolhas (a "embalagem").
 * Embrulha outra bolha qualquer para lhe acrescentar comportamento
 * (fechada, bomba, triplo), sem criar uma classe por cada combinação.
 *
 * - É uma Bolha (implements Bolha) → o jogo trata-a como outra bolha qualquer
 * - Tem uma Bolha (atributo bolha) → a bolha que está embrulhada
 * - Por defeito, todos os métodos DELEGAM na bolha de dentro.
 *   As subclasses só fazem override do que muda.
 *
 * É abstrata porque sozinha não acrescenta nada.
 */
public abstract class BolhaDecorator implements Bolha {

	// a bolha que está "dentro da embalagem"
	private final Bolha bolha;

	/**
	 * Cria o decorador à volta de uma bolha.
	 *
	 * @param bolha  a bolha a embrulhar (pode ser outro decorador)
	 * @param imagem a imagem composta (bolha + desenho do decorador)
	 */
	protected BolhaDecorator(Bolha bolha, ComponenteVisual imagem) {
		this.bolha = bolha;
		// a bolha de dentro passa a mostrar a imagem composta
		bolha.setImagem(imagem);
	}

	/** Dá acesso à bolha de dentro às subclasses */
	protected Bolha getBolha() {
		return bolha;
	}

	// ===== TODOS OS MÉTODOS DE Bolha: DELEGAR NA BOLHA DE DENTRO =====

	@Override
	public boolean estaFixa() {
		return bolha.estaFixa();
	}

	@Override
	public boolean rebentar() {
		return bolha.rebentar();
	}

	@Override
	public void impactada(Bolha b) {
		bolha.impactada(b);
	}

	@Override
	public void cair() {
		bolha.cair();
	}

	@Override
	public boolean temCor(Cor c) {
		return bolha.temCor(c);
	}

	@Override
	public Cor getCor() {
		return bolha.getCor();
	}

	@Override
	public void setCor(Cor c) {
		bolha.setCor(c);
	}

	@Override
	public Set<Cor> getCores() {
		return bolha.getCores();
	}

	@Override
	public Mundo getMundo() {
		return bolha.getMundo();
	}

	@Override
	public ComponenteVisual getImagem() {
		return bolha.getImagem();
	}

	@Override
	public void setImagem(ComponenteVisual img) {
		bolha.setImagem(img);
	}

	@Override
	public void setPosicao(Mundo m, Point p) {
		bolha.setPosicao(m, p);
	}

	@Override
	public Point getPosicaoGrelha() {
		return bolha.getPosicaoGrelha();
	}

	@Override
	public void desenhar(Graphics2D g) {
		bolha.desenhar(g);
	}

	@Override
	public void desenhar(Graphics2D g, float x, float y) {
		bolha.desenhar(g, x, y);
	}
}