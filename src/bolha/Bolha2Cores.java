package bolha;

import java.util.Set;

import prof.jogos2D.image.ComponenteVisual;

/**
 * Representa uma bolha com duas cores
 * 
 */
public class Bolha2Cores extends BolhaNormal {

	private Cor cor2;

	/**
	 * Cria uma bolha com duas cores
	 * 
	 * @param cor    a cor principal
	 * @param cor2   a cor secundária
	 * @param imagem a imagem que representa a bolha
	 */
	public Bolha2Cores(Cor cor, Cor cor2, ComponenteVisual imagem) {
		super(cor, imagem);
		this.cor2 = cor2;
	}

	@Override
	public Set<Cor> getCores() {
		return Set.of(getCor(), cor2);
	}

	@Override
	public boolean temCor(Cor c) {
		return getCor() == c || cor2 == c;
	}
}
