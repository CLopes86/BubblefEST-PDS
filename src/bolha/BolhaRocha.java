package bolha;

import java.util.Set;

import prof.jogos2D.image.ComponenteVisual;

/**
 * Bolha que não pode ser rebentada e que, quando ligada a uma das paredes
 * laterais ou ao teto, fica presa
 */
public class BolhaRocha extends BolhaNormal {

	public BolhaRocha(ComponenteVisual imagem) {
		super(Cor.SEM_COR, imagem);
	}

	@Override
	public boolean estaFixa() {
		// está fixa quando está ligada a uma das paredes laterais ou ao teto
		return getPosicaoGrelha().x == 0 || getPosicaoGrelha().x == getMundo().getGrelha().getNumColunas() - 1;
	}

	@Override
	public boolean rebentar() {
		return false;
	}

	@Override
	public Set<Cor> getCores() {
		// não tem cor
		return Set.of();
	}
}
