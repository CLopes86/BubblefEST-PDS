package bolha;

import java.util.concurrent.ThreadLocalRandom;

import prof.jogos2D.image.ComponenteVisual;

/**
 * Bolha sorteio: tem uma cor, mas muda de cor aleatoriamente sempre que
 * é impactada (quando um projétil pára ao lado dela sem a rebentar).
 *
 * É uma bolha normal com um comportamento diferente no impactada(),
 * por isso usa-se HERANÇA (extends BolhaNormal) com override.
 */

public class BolhaSorteio extends BolhaNormal {
	
	private ComponenteVisual[] imagens;

	public BolhaSorteio(Cor cor, ComponenteVisual[] imagens) {
		super(cor, imagens[cor.ordinal()]);
		this.imagens = imagens;
		// TODO Auto-generated constructor stub
	}
	
	/**
	 * Quando é impactada, sorteia uma cor nova (diferente da atual)
	 * e passa a mostrar a imagem dessa cor.
	 */
	@Override
	public void impactada(Bolha b) {
		int numCores = Cor.values().length - 1;
		
		Cor nova;
		do {
			// sorteia um número de 0 a numCores-1 e vai buscar a cor com essa ordem
			int idx = ThreadLocalRandom.current().nextInt(numCores);
			nova = Cor.values()[idx];
		} while (nova == getCor());   // se saiu a mesma cor, sorteia outra vez

		setCor(nova);                          // muda a cor
		setImagem(imagens[nova.ordinal()]);    // muda a imagem para a da nova cor
	}
	}


