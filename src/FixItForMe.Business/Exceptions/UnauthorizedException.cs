namespace FixItForMe.Business.Exceptions;

public class UnauthorizedException(string message = "Authentication required.") : Exception(message);