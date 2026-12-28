package tn.padelconnect.tournament;
class BusinessException extends RuntimeException {
    final int status;
    BusinessException(int status,String message){super(message);this.status=status;}
}
