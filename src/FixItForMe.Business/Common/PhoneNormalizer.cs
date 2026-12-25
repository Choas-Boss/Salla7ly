namespace FixItForMe.Business.Common;

using System.Text.RegularExpressions;
public static class PhoneNormalizer
{
    private static readonly Regex E164 = new(@"^\+201[0125][0-9]{8}$", RegexOptions.Compiled);
    public static bool TryNormalize(string? input, out string e164)
    {
        e164 = "";

        if (string.IsNullOrWhiteSpace(input))
            return false;

        var s = new string(input.Where(c => char.IsDigit(c) || c == '+').ToArray());

        if (s.StartsWith("0020"))
            s = "+" + s[2..];

        else if (s.StartsWith("20"))
            s = "+" + s;

        else if (s.StartsWith("01"))
            s = "+2" + s;

        if (!E164.IsMatch(s))
            return false;

        e164 = s;
        return true;
    }
}