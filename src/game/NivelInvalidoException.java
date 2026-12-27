package game;

/**
 * Exceção lançada quando um ficheiro de nível (.nvl) está mal escrito:
 * tipo de bolha desconhecido, objetivo desconhecido, número inválido,
 * valores em falta, etc.
 *
 * É VERIFICADA (extends Exception): um ficheiro mal escrito é um erro
 * externo e previsível, por isso o compilador obriga a tratá-lo.
 */
public class NivelInvalidoException extends Exception {

	// número de versão (o Eclipse pede-o em todas as classes de exceção)
	private static final long serialVersionUID = 1L;

	/**
	 * Cria a exceção.
	 *
	 * @param mensagem a explicação do erro
	 * @param causa    a exceção original que provocou o erro
	 */
	public NivelInvalidoException(String mensagem, Throwable causa) {
		super(mensagem, causa);   // a Exception guarda a mensagem e a causa
	}
}