using FixItForMe.DataAccess.Context;

namespace FixItForMe.DataAccess.Repositories;

public class GenericRepository<T>(AppDbContext db) : IGenericRepository<T> where T : class
{
    public IQueryable<T> Query()
        => db.Set<T>();
    public async Task AddAsync(T e, CancellationToken ct = default)
        => await db.Set<T>().AddAsync(e, ct);
    public void Remove(T e)
        => db.Set<T>().Remove(e);
}
