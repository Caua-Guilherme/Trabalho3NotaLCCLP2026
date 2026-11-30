package AgendamentoHorarios;

public class CPF {
   private String cpf;

   public CPF(String cpf) {
      this.cpf = cpf;
   }
   public CPF(String cpf) throws CpfInvalidoException {
       if (this.cpf == null) {
           throw CpfInvalidoException{

           }
       }
   }
}
