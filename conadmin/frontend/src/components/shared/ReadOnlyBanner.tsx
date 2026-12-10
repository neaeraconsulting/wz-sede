import { MdWarning } from "react-icons/md"

const ReadOnlyBanner = () => (
  <div className="flex items-center justify-center gap-2 bg-amber-400 py-2 text-sm font-bold text-amber-900">
    <MdWarning size={18} />
    READ-ONLY MODE — Changes are disabled
    <MdWarning size={18} />
  </div>
)

export default ReadOnlyBanner
