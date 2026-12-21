using Microsoft.Extensions.Logging;

namespace FixItForMe.Business.Infrastructure;

public class SmsSender(ILogger<SmsSender> log) : ISmsSender
{
    public Task SendAsync(string phone, string message, CancellationToken ct = default)
    {
        log.LogWarning("[FAKE SMS] to {Phone}: {Message}", phone, message);
        return Task.CompletedTask;
    }
}
