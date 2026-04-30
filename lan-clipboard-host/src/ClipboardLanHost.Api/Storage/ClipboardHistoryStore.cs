using ClipboardLanHost.Api.Clipboard;

namespace ClipboardLanHost.Api.Storage;

public sealed class ClipboardHistoryStore
{
    private readonly LinkedList<ClipboardEntry> _entries = new();
    private readonly Lock _lock = new();

    public void Add(ClipboardEntry entry)
    {
        lock (_lock)
        {
            _entries.AddFirst(entry);

            while (_entries.Count > 30)
            {
                _entries.RemoveLast();
            }
        }
    }

    public IReadOnlyList<ClipboardEntry> GetAll()
    {
        lock (_lock)
        {
            return _entries.ToList();
        }
    }

    public ClipboardEntry? GetById(string id)
    {
        lock (_lock)
        {
            return _entries.FirstOrDefault(entry => entry.Id == id);
        }
    }

    public bool Remove(string id)
    {
        lock (_lock)
        {
            var node = _entries.First;

            while (node is not null)
            {
                if (node.Value.Id == id)
                {
                    _entries.Remove(node);
                    return true;
                }

                node = node.Next;
            }

            return false;
        }
    }

    public void Clear()
    {
        lock (_lock)
        {
            _entries.Clear();
        }
    }
}
