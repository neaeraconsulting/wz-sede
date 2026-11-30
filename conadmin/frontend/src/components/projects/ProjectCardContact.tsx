import React from "react"
import { ProjectContactGetDto as Contact } from "@client-api"
import { HiOutlineEnvelope } from "react-icons/hi2"

interface ProjectCardContactProps {
  contact: Contact
}

const ProjectCardContact: React.FC<ProjectCardContactProps> = ({ contact }) => {
  return (
    <div className="p-1">
      <p className="text-xs italic">{contact.contactType?.name}:</p>
      {contact.contact?.email ? (
        <a
          href={`mailto:${contact.contact?.email}`}
          target="_blank"
          rel="noopener noreferrer"
          className="group/link flex items-center space-x-1 text-blue-800 underline dark:text-blue-300">
          <span className="text-sm font-semibold">
            {contact.contact?.firstName} {contact.contact?.lastName}
          </span>
          <HiOutlineEnvelope className="text-sm group-hover/link:animate-bounce" />
        </a>
      ) : (
        <p className="text-sm font-semibold">
          {contact.contact?.firstName} {contact.contact?.lastName}
        </p>
      )}
      <p className="text-sm">{contact.contact?.phone}</p>
    </div>
  )
}

export default ProjectCardContact
