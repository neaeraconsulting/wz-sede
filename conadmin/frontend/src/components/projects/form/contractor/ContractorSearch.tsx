import React from "react"
import { TbPlus } from "react-icons/tb"
import { ComboBox } from "../../../shared/forms/combo-box/ComboBox"
import type { ComboBoxOption } from "../../../shared/forms/combo-box/types"

interface ContractorSearchProps {
  searchTerm: string
  onSearchTermChange: (value: string) => void
  selectedContractorId: number | null
  onSelectContractor: (contractorId: number) => void
  options: ComboBoxOption<number>[]
  isLoading: boolean
  onCreateNew: () => void
}

export const ContractorSearch: React.FC<ContractorSearchProps> = ({
  searchTerm,
  onSearchTermChange,
  selectedContractorId,
  onSelectContractor,
  options,
  isLoading,
  onCreateNew,
}) => {
  return (
    <div>
      <ComboBox
        id="contractor-search"
        labelText="Search Contractors"
        placeholder="Search contractors by name..."
        inputValue={searchTerm}
        onInputValueChange={onSearchTermChange}
        value={selectedContractorId}
        onSelect={onSelectContractor}
        options={options}
        isLoading={isLoading}
        loadingText="Searching contractors..."
        noResultsText="No contractors found"
        background="page"
        renderFooter={() => {
          if (searchTerm.trim().length > 1 && !isLoading) {
            return (
              <div
                className="cursor-pointer p-3 text-sm hover:bg-blue-50 dark:hover:bg-neutral-700"
                onClick={onCreateNew}>
                <div className="flex items-center gap-2 font-medium text-blue-600 dark:text-blue-400">
                  <TbPlus className="h-4 w-4" />
                  Create new contractor
                  <span className="text-gray-500 dark:text-neutral-400">
                    &quot;{searchTerm.trim()}&quot;
                  </span>
                </div>
                <div className="text-gray-500 dark:text-neutral-400">
                  Add a new contractor to ConAdmin
                </div>
              </div>
            )
          }
          return null
        }}
      />
    </div>
  )
}
