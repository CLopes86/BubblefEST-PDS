package mundo.fimjogo;

import mundo.Mundo;


/**
 * Objetivo de VITÓRIA: rebentar todas as bolhas.
 * No ficheiro .nvl aparece como: TODAS
 *
 * É uma FOLHA do padrão Composite: um objetivo simples,
 * que responde sozinho à pergunta da interface Objetivo.
 */
public class VitoriaTodas implements Objetivo {

	
	 /**
     * O objetivo é atingido quando já não há bolhas na grelha.
     *
     * @param m o mundo no estado atual
     * @return true se o mundo já não tem bolhas
     */
	@Override
	public boolean atingido(Mundo m) {
		// TODO Auto-generated method stub
		return m.estaVazio();
	}

}
