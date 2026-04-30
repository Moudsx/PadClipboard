using Xunit;

namespace ClipboardLanHost.Api.Tests;

public class SmokeTests
{
    [Fact]
    public void HostAssembly_ShouldLoad()
    {
        var assembly = typeof(Program).Assembly;
        Assert.NotNull(assembly);
    }
}
