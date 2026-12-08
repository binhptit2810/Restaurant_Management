interface ModulePlaceholderPageProps {
  title: string;
  moduleName: string;
  owner: string;
  description: string;
}

export function ModulePlaceholderPage({
  title,
  moduleName,
  owner,
  description,
}: ModulePlaceholderPageProps) {
  return (
    <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 shadow-xs">
      <span className="inline-flex rounded-full bg-amber-100 px-3 py-1 text-xs font-semibold text-amber-800">
        Module: {moduleName} · Phụ trách: {owner}
      </span>
      <h1 className="mt-3 text-2xl font-bold text-slate-900">{title}</h1>
      <p className="mt-2 max-w-2xl text-sm text-slate-600">{description}</p>
      <p className="mt-4 text-xs text-slate-400">
        Trang khung nền tảng (placeholder) — xem hướng dẫn phát triển tính năng tại{' '}
        <code>docs/module-checklist.md</code>.
      </p>
    </div>
  );
}
