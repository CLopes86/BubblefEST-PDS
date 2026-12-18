package mundo.fimjogo;

import bolha.Cor;
import mundo.Mundo;


/**
 * Objetivo de VITÓRIA: rebentar todas as bolhas de uma dada cor.
 * No ficheiro .nvl aparece como: COR,c  (c = número da cor, de 1 a 6)
 *
 * É uma FOLHA do padrão Composite.
 */
public class ObjetivoCorEliminada implements Objetivo {
	 // ATRIBUTO: a cor que o jogador tem de eliminar.
	private Cor cor;
	
	 /**
     * CONSTRUTOR: cria o objetivo e guarda a cor.
     *
     * @param cor a cor que tem de deixar de existir na grelha
     */
	public ObjetivoCorEliminada(Cor cor) {
		this.cor = cor;
	}

	 /**
     * O objetivo é atingido quando a cor já não existe na grelha.
     *
     * @param m o mundo no estado atual
     * @return true se já não há bolhas desta cor
     */
	@Override
	public boolean atingido(Mundo m) {
		 // m.getGrelha()           → vai buscar a grelha ao mundo
        // .coresPresentes()       → lista das cores que ainda existem na grelha
        // .contains(cor)          → true se a lista tem a nossa cor
        // !                       → "NÃO": inverte o resultado
        // Ou seja: atingido se a lista NÃO contém a cor.
		return !m.getGrelha().coresPresentes().contains(cor);
	}

}
