package bolha;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import mundo.Grelha;
import prof.jogos2D.image.ComponenteVisual;

/**
 * DECORATOR: bolha com uma bomba. Pode embrulhar qualquer tipo de bolha.
 * Quando rebenta, rebenta também todas as bolhas até 2 células de distância.
 */
public class BolhaBomba extends BolhaDecorator {

	/**
	 * Cria a bolha bomba.
	 *
	 * @param bolha  a bolha que leva a bomba (qualquer tipo)
	 * @param imagem a imagem composta (bolha + bomba)
	 */
	public BolhaBomba(Bolha bolha, ComponenteVisual imagem) {
		super(bolha, imagem);
	}

	/**
	 * Rebenta a bolha de dentro e depois explode tudo à volta (2 células).
	 *
	 * @return true se rebentou
	 */
	@Override
	public boolean rebentar() {
		// 1. primeiro rebenta a bolha de dentro; se ela não rebentou, não explode
		if (!super.rebentar())
			return false;

		Grelha g = getMundo().getGrelha();

		// 2. anel 1: as bolhas vizinhas da bomba
		List<Bolha> anel1 = g.bolhasVizinhas(getPosicaoGrelha());

		// anel 2: junta também as vizinhas de cada uma do anel 1.
		// Um Set não aceita repetidos, por isso cada bolha só aparece uma vez.
		Set<Bolha> alcance = new HashSet<>(anel1);
		for (Bolha b : anel1)
			alcance.addAll(g.bolhasVizinhas(b.getPosicaoGrelha()));

		// 3. rebenta todas as que AINDA estão na grelha
		//    (outra bomba pode já ter rebentado algumas)
		for (Bolha b : alcance)
			if (g.getBolha(b.getPosicaoGrelha()) == b)
				b.rebentar();

		return true;
	}
}