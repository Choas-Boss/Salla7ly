namespace FixItForMe.DataAccess.Repositories;

public interface IGenericRepository<T> where T : class
{
    IQueryable<T> Query();
    Task AddAsync(T entity, CancellationToken ct = default);
    void Remove(T entity);
}
