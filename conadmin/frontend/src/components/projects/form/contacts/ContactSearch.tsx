import React from "react"
import { TbPlus } from "react-icons/tb"
import { ComboBox } from "../../../shared/forms/combo-box/ComboBox"
import type { ComboBoxOption } from "../../../shared/forms/combo-box/types"

interface ContactSearchProps {
  searchTerm: string
  onSearchChange: (value: string) => void
  onSelectContact: (contactId: number) => void
  onCreateNew: () => void
  options: ComboBoxOption<number>[]
  loading: boolean
  selectedContactId?: number | null
  idx: number
}

export const ContactSearch: React.FC<ContactSearchProps> = ({
  searchTerm,
  onSearchChange,
  onSelectContact,
  onCreateNew,
  options,
  loading,
  selectedContactId,
  idx,
}) => {
  return (
    <div>
      <ComboBox
        id={`contacts.${idx}.search`}
        labelText="Search for Contact"
        placeholder="Type name or email to search..."
        inputValue={searchTerm}
        onInputValueChange={onSearchChange}
        value={selectedContactId}
        onSelect={onSelectContact}
        options={options}
        isLoading={loading}
        loadingText="Searching contacts..."
        noResultsText="No contacts found"
        background="page"
        renderFooter={() => {
          if (searchTerm.trim().length > 1 && !loading) {
            return (
              <div
                className="cursor-pointer p-3 text-sm hover:bg-blue-50 dark:hover:bg-neutral-700"
                onClick={onCreateNew}>
                <div className="flex items-center gap-2 font-medium text-blue-600 dark:text-blue-400">
                  <TbPlus className="h-4 w-4" />
                  Create new contact
                  <span className="text-gray-500 dark:text-neutral-400">
                    &quot;{searchTerm.trim()}&quot;
                  </span>
                </div>
                <div className="text-gray-500 dark:text-neutral-400">
                  Add a new contact to ConAdmin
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
