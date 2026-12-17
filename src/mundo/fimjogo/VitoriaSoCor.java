package mundo.fimjogo;

import mundo.Mundo;

import java.util.List;

import bolha.Cor;


/**
 * Objetivo de VITÓRIA: rebentar todas as bolhas, menos as de uma cor,
 * ou seja, no fim só podem sobrar bolhas dessa cor.
 * No ficheiro .nvl aparece como: SOCOR,c  (c = número da cor, de 1 a 6)
 *
 * É uma FOLHA do padrão Composite.
 */
public class VitoriaSoCor implements Objetivo{
	private Cor cor;
	
	
	  /**
     * CONSTRUTOR: cria o objetivo e guarda a cor.
     *
     * @param cor a única cor que pode ficar na grelha
     */
	public VitoriaSoCor(Cor cor) {
		this.cor = cor;
	}

	 /**
     * O objetivo é atingido quando só resta uma cor na grelha
     * e essa cor é a cor pedida.
     *
     * @param m o mundo no estado atual
     * @return true se só sobram bolhas da cor pedida
     */
	@Override
	public boolean atingido(Mundo m) {
		
		 // Vamos buscar a lista das cores que ainda existem na grelha.
        // Guardamos numa variável porque vamos usá-la DUAS vezes:
        // assim só pedimos a lista à grelha uma vez (mais eficiente).
		List<Cor> cores = m.getGrelha().coresPresentes();
		
		// Condição 1: cores.size() == 1  → só sobra uma cor
        // Condição 2: cores.contains(cor) → e essa cor é a nossa
        // &&  → as duas têm de ser verdade (E)
		return cores.size() == 1 && cores.contains(cor);
	}

}
